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

import cn.dev33.satoken.listener.SaTokenListenerForSimple;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;
import cn.hutool.core.convert.Convert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import top.continew.admin.common.context.UserContext;
import top.continew.admin.common.context.UserContextHolder;

/**
 * Sa-Token 登录事件监听器（零侵入底座登录流程，登录成功后自动同步权限与数据权限至 Redis Session）
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SaTokenCloudLoginListener extends SaTokenListenerForSimple {

    private final DataPermissionSessionSyncService dataPermissionSessionSyncService;

    @Override
    public void doLogin(String loginType, Object loginId, String tokenValue,
        SaLoginParameter loginParameter) {
        Long userId = Convert.toLong(loginId);
        if (userId == null) {
            return;
        }
        try {
            UserContext userContext = UserContextHolder.getContext(userId);
            if (userContext != null) {
                dataPermissionSessionSyncService.syncToSession(userContext);
            }
        } catch (Exception ex) {
            log.warn("登录后同步数据权限上下文至 Redis Session 失败，userId={}，err={}", userId, ex.getMessage());
        }
    }
}
