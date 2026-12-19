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

package top.continew.cloud.common.web.security;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import top.continew.cloud.common.core.constant.CloudServiceConstants;
import top.continew.cloud.common.core.model.DataPermissionContextDTO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 基于共享 Sa-Token Redis Session 的零 RPC 权限与角色认证实现
 *
 * <p>供下游业务微服务使用，使 {@code @SaCheckPermission} 与 {@code @SaCheckRole}
 * 直接读取由 {@code continew-system} 同步至 Redis Session 的权限与角色集合。</p>
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Slf4j
public class CloudRedisStpInterface implements StpInterface {

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        DataPermissionContextDTO context = getSessionContext(loginId);
        if (context == null || context.getPermissions() == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(context.getPermissions());
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        DataPermissionContextDTO context = getSessionContext(loginId);
        if (context == null || context.getRoleCodes() == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(context.getRoleCodes());
    }

    private DataPermissionContextDTO getSessionContext(Object loginId) {
        if (loginId == null) {
            return null;
        }
        try {
            SaSession session = StpUtil.getSessionByLoginId(loginId, false);
            if (session == null) {
                return null;
            }
            Object raw = session.get(CloudServiceConstants.DATA_PERMISSION_SESSION_KEY);
            if (raw instanceof DataPermissionContextDTO dto) {
                return dto;
            }
        } catch (Exception ex) {
            log.debug("读取 Redis Session 权限上下文失败，loginId={}，err={}", loginId, ex.getMessage());
        }
        return null;
    }
}
