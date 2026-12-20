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

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.dao.SaTokenDaoForRedisson;
import cn.dev33.satoken.jwt.StpLogicJwtForSimple;
import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaHttpMethod;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RedissonClient;
import org.redisson.codec.JsonJacksonCodec;
import org.redisson.spring.starter.RedissonAutoConfigurationCustomizer;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import top.continew.cloud.common.core.model.CloudResult;

/**
 * 网关 Sa-Token Reactor 统一鉴权配置
 *
 * <p>与 {@code continew-server} 保持一致的 {@code jwt-simple} 模式，放行 CORS {@code OPTIONS}
 * 预检请求，并在鉴权失败时返回标准 HTTP 401 JSON 响应。</p>
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Configuration
@RequiredArgsConstructor
public class SaTokenGatewayConfig {

    private final GatewaySecurityProperties securityProperties;

    // 与系统服务保持相同编码，否则活跃时间带有 JSON 引号，Same-Token 也无法互认。
    @Bean
    RedissonAutoConfigurationCustomizer sessionCodec(RedisProperties redis) {
        return config -> {
            config.setCodec(new JsonJacksonCodec());
            if ("".equals(redis.getPassword()) && redis.getCluster() == null
                && redis.getSentinel() == null && redis.getUrl() == null) {
                config.useSingleServer().setPassword(null);
            }
        };
    }

    @Bean
    SaTokenDao sessionDao(RedissonClient client) {
        return new SaTokenDaoForRedisson(client);
    }

    /**
     * 对齐 continew-server 的 jwt-simple 模式
     *
     * @return StpLogicJwtForSimple 实例
     */
    @Bean
    public StpLogic getStpLogicJwt() {
        return new StpLogicJwtForSimple();
    }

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
            .setAuth(obj -> {
                SaRouter.match(SaHttpMethod.OPTIONS).stop();
                SaRouter.match("/**", r -> StpUtil.checkLogin());
            })
            .setError(e -> {
                // Sa-Token 1.45 的 setStatus 仍调用 Spring 5 的 HttpStatus 方法签名。
                ServerHttpResponse response =
                    (ServerHttpResponse) SaHolder.getResponse().getSource();
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                return JSONUtil.toJsonStr(CloudResult.fail("401", "未登录或登录态已失效"));
            });
    }
}
