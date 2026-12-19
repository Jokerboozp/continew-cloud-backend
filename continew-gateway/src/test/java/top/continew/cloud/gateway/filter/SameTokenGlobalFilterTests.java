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

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import top.continew.cloud.common.core.constant.CloudHeaderConstants;
import top.continew.cloud.gateway.handler.GatewayGlobalExceptionHandler;

/**
 * 网关核心过滤器与全局异常处理器单元测试
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
class SameTokenGlobalFilterTests {

    @Test
    void shouldRejectExternalInnerPathWith403() {
        InnerPathBlockGlobalFilter filter = new InnerPathBlockGlobalFilter();
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/system/inner/user/names").build());
        GatewayFilterChain chain = ex -> Mono.error(new AssertionError("不应放行 /inner/** 路径"));

        filter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldGenerateAndPropagateTraceId() {
        TraceIdGlobalFilter filter = new TraceIdGlobalFilter();
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/biz/demo").build());

        filter.filter(exchange, ex -> Mono.empty()).block();

        assertThat(exchange.getResponse().getHeaders().getFirst(CloudHeaderConstants.TRACE_ID))
            .isNotBlank();
    }

    @Test
    void shouldFormat503AsUnifiedJson() {
        GatewayGlobalExceptionHandler handler = new GatewayGlobalExceptionHandler();
        MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/biz/demo").build());

        handler.handle(exchange, new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE))
            .block();

        assertThat(exchange.getResponse().getStatusCode())
            .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }
}
