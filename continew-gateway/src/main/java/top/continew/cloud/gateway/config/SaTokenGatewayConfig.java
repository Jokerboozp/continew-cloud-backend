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

package top.continew.cloud.gateway.config;

import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import top.continew.cloud.common.core.model.CloudResult;

/**
 * 网关 Sa-Token Reactor 统一鉴权配置
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Configuration
@RequiredArgsConstructor
public class SaTokenGatewayConfig {

    private final GatewaySecurityProperties securityProperties;

    /**
     * 注册响应式统一鉴权过滤器
     *
     * @return SaReactorFilter 实例
     */
    @Bean
    public SaReactorFilter saReactorFilter() {
        String[] excludes = securityProperties.getExcludes().toArray(new String[0]);
        return new SaReactorFilter()
            .addInclude("/**")
            .addExclude(excludes)
            .setAuth(obj -> SaRouter.match("/**", r -> StpUtil.checkLogin()))
            .setError(
                e -> JSONUtil.toJsonStr(CloudResult.fail("401", "未登录或登录态已失效：" + e.getMessage())));
    }
}
