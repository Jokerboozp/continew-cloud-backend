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

package top.continew.cloud.common.web.datapermission;

import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import top.continew.cloud.common.core.constant.CloudServiceConstants;
import top.continew.cloud.common.core.model.DataPermissionContextDTO;
import top.continew.starter.core.util.CollUtils;
import top.continew.starter.extension.datapermission.enums.DataScope;
import top.continew.starter.extension.datapermission.model.RoleData;
import top.continew.starter.extension.datapermission.model.UserData;
import top.continew.starter.extension.datapermission.provider.DataPermissionUserDataProvider;

/**
 * 基于共享 Sa-Token Redis Session 的零 RPC 数据权限提供者
 *
 * <p>由 {@code continew-system} 在登录及角色/部门变更时将 {@link DataPermissionContextDTO}
 * 写入 Sa-Token Session，业务微服务直接从共享 Redis 读取，实现数据权限 SQL 拦截零 RPC、零跨库。</p>
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Slf4j
public class CloudRedisDataPermissionProvider implements DataPermissionUserDataProvider {

    @Override
    public boolean isFilter() {
        DataPermissionContextDTO context = getSessionContext();
        if (context == null) {
            return false;
        }
        return !context.isSuperAdmin() && !context.isTenantAdmin();
    }

    @Override
    public UserData getUserData() {
        DataPermissionContextDTO context = getSessionContext();
        UserData userData = new UserData();
        if (context == null) {
            return userData;
        }
        userData.setUserId(context.getUserId());
        userData.setDeptId(context.getDeptId());
        userData.setRoles(CollUtils.mapToSet(context.getRoles(), role -> new RoleData(
            role.getRoleId(),
            DataScope.valueOf(role.getDataScope()))));
        return userData;
    }

    private DataPermissionContextDTO getSessionContext() {
        try {
            if (!StpUtil.isLogin()) {
                return null;
            }
            Object raw =
                StpUtil.getSession().get(CloudServiceConstants.DATA_PERMISSION_SESSION_KEY);
            if (raw instanceof DataPermissionContextDTO dto) {
                return dto;
            }
        } catch (Exception ex) {
            log.debug("读取 Redis 数据权限上下文失败：{}", ex.getMessage());
        }
        return null;
    }
}
