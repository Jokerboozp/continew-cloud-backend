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

package top.continew.cloud.common.feign.interceptor;

import static org.assertj.core.api.Assertions.assertThat;

import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import top.continew.cloud.common.core.constant.CloudHeaderConstants;
import top.continew.starter.extension.tenant.context.TenantContext;
import top.continew.starter.extension.tenant.context.TenantContextHolder;

/**
 * {@link FeignContextInterceptor} 单元测试
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
class FeignContextInterceptorTests {

    @AfterEach
    void tearDown() {
        TenantContextHolder.clear();
        RequestContextHolder.resetRequestAttributes();
        MDC.clear();
    }

    @Test
    void shouldPropagateTenantAuthAndTraceHeaders() {
        TenantContext tenantContext = new TenantContext();
        tenantContext.setTenantId(1001L);
        TenantContextHolder.setContext(tenantContext);
        MDC.put(CloudHeaderConstants.MDC_TRACE_ID, "trace-abc-123");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(CloudHeaderConstants.AUTHORIZATION, "Bearer test-token");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        RequestTemplate template = new RequestTemplate();
        new FeignContextInterceptor().apply(template);

        assertThat(template.headers().get(CloudHeaderConstants.TENANT_ID)).containsExactly("1001");
        assertThat(template.headers().get(CloudHeaderConstants.AUTHORIZATION))
            .containsExactly("Bearer test-token");
        assertThat(template.headers().get(CloudHeaderConstants.TRACE_ID))
            .containsExactly("trace-abc-123");
    }
}
