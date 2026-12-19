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

package top.continew.cloud.common.web.filter;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import top.continew.cloud.common.core.constant.CloudHeaderConstants;
import top.continew.starter.extension.tenant.context.TenantContextHolder;

import jakarta.servlet.FilterChain;
import java.util.concurrent.atomic.AtomicReference;

/**
 * {@link CloudContextFilter} 单元测试
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
class CloudContextFilterTests {

    @Test
    void shouldBindAndClearTenantAndTraceContext() throws Exception {
        CloudContextFilter filter = new CloudContextFilter();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(CloudHeaderConstants.TENANT_ID, "2026");
        request.addHeader(CloudHeaderConstants.TRACE_ID, "trace-xyz");
        MockHttpServletResponse response = new MockHttpServletResponse();

        AtomicReference<Long> capturedTenant = new AtomicReference<>();
        AtomicReference<String> capturedTrace = new AtomicReference<>();
        FilterChain chain = (req, res) -> {
            capturedTenant.set(TenantContextHolder.getTenantId());
            capturedTrace.set(MDC.get(CloudHeaderConstants.MDC_TRACE_ID));
        };

        filter.doFilter(request, response, chain);

        assertThat(capturedTenant.get()).isEqualTo(2026L);
        assertThat(capturedTrace.get()).isEqualTo("trace-xyz");
        assertThat(response.getHeader(CloudHeaderConstants.TRACE_ID)).isEqualTo("trace-xyz");
        assertThat(TenantContextHolder.getTenantId()).isNull();
        assertThat(MDC.get(CloudHeaderConstants.MDC_TRACE_ID)).isNull();
    }
}
