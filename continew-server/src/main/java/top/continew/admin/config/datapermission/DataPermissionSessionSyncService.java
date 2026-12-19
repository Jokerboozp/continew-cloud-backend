/*
 * Copyright (c) 2022-present Charles7c Authors. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package top.continew.admin.config.datapermission;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import top.continew.admin.common.context.UserContext;
import top.continew.admin.system.service.DeptService;
import top.continew.admin.system.service.RoleDeptService;
import top.continew.cloud.common.core.constant.CloudServiceConstants;
import top.continew.cloud.common.core.model.DataPermissionContextDTO;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 数据权限上下文同步服务
 *
 * <p>在用户登录及角色/部门变更时，由 {@code continew-system} 预计算角色数据范围与可见部门集合，
 * 写入共享 Sa-Token Redis Session，供下游业务微服务零 RPC、零跨库执行数据权限 SQL 拦截。</p>
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataPermissionSessionSyncService {

    private final DeptService deptService;
    private final RoleDeptService roleDeptService;

    /**
     * 预计算并将数据权限上下文同步写入 Sa-Token Redis Session
     *
     * @param userContext 当前用户上下文
     */
    public void syncToSession(UserContext userContext) {
        if (userContext == null || userContext.getId() == null) {
            return;
        }
        Set<Long> baseDeptIds = new HashSet<>();
        if (userContext.getDeptId() != null) {
            baseDeptIds.add(userContext.getDeptId());
            deptService.listChildren(userContext.getDeptId())
                .forEach(dept -> baseDeptIds.add(dept.getId()));
        }
        Set<DataPermissionContextDTO.RoleScope> roleScopes = userContext.getRoles() == null
            ? Set.of()
            : userContext.getRoles().stream().map(role -> {
                Set<Long> visibleDeptIds = new HashSet<>(baseDeptIds);
                List<Long> customDeptIds = roleDeptService.listDeptIdByRoleId(role.getId());
                if (customDeptIds != null) {
                    visibleDeptIds.addAll(customDeptIds);
                }
                return new DataPermissionContextDTO.RoleScope(
                    role.getId(),
                    role.getDataScope().name(),
                    visibleDeptIds);
            }).collect(Collectors.toSet());

        DataPermissionContextDTO dto = new DataPermissionContextDTO();
        dto.setUserId(userContext.getId());
        dto.setDeptId(userContext.getDeptId());
        dto.setSuperAdmin(userContext.isSuperAdmin());
        dto.setTenantAdmin(userContext.isTenantAdmin());
        dto.setRoles(roleScopes);
        dto.setRoleCodes(
            userContext.getRoleCodes() != null ? userContext.getRoleCodes() : Set.of());
        dto.setPermissions(
            userContext.getPermissions() != null ? userContext.getPermissions() : Set.of());

        SaSession session = StpUtil.getSessionByLoginId(userContext.getId(), false);
        if (session != null) {
            session.set(CloudServiceConstants.DATA_PERMISSION_SESSION_KEY, dto);
            log.debug("已同步用户数据权限上下文到 Redis Session: userId={}, roles={}",
                userContext.getId(), roleScopes.size());
        }
    }
}
