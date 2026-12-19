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

package top.continew.cloud.gateway.filter;

import cn.dev33.satoken.same.SaSameUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import top.continew.cloud.common.core.constant.CloudHeaderConstants;
import top.continew.cloud.common.core.model.CloudResult;

import java.nio.charset.StandardCharsets;

/**
 * 网关防绕过与上下文注入全局过滤器
 *
 * <p>核心职责：</p>
 * <ol>
 *   <li>拒绝所有公网对 {@code /inner/**} 内部契约路径的访问；</li>
 *   <li>清除外部客户端可能伪造的 {@code Same-Token} 请求头；</li>
 *   <li>向下游转发请求注入合法的 {@code Same-Token} 与 {@code X-Trace-Id}。</li>
 * </ol>
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Component
public class SameTokenGlobalFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 1. 严禁公网访问内部 Feign 接口路径
        if (StrUtil.contains(path, CloudHeaderConstants.INNER_PATH_PREFIX)
            || StrUtil.endWith(path, "/inner")) {
            return forbidden(exchange.getResponse(), "禁止通过网关访问内部微服务接口");
        }

        // 2. 清除外部伪造的 Same-Token，注入合法的 Same-Token 与 TraceId
        String traceId = request.getHeaders().getFirst(CloudHeaderConstants.TRACE_ID);
        if (StrUtil.isBlank(traceId)) {
            traceId = IdUtil.fastSimpleUUID();
        }
        String finalTraceId = traceId;
        ServerHttpRequest mutatedRequest = request.mutate()
            .headers(headers -> {
                headers.remove(SaSameUtil.SAME_TOKEN);
                headers.set(SaSameUtil.SAME_TOKEN, SaSameUtil.getToken());
                headers.set(CloudHeaderConstants.TRACE_ID, finalTraceId);
            })
            .build();
        exchange.getResponse().getHeaders().set(CloudHeaderConstants.TRACE_ID, finalTraceId);
        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    private Mono<Void> forbidden(ServerHttpResponse response, String message) {
        response.setStatusCode(HttpStatus.FORBIDDEN);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] bytes =
            JSONUtil.toJsonStr(CloudResult.fail("403", message)).getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }
}
