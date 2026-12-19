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

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;
import top.continew.cloud.common.core.constant.CloudHeaderConstants;
import top.continew.starter.extension.tenant.context.TenantContext;
import top.continew.starter.extension.tenant.context.TenantContextHolder;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 跨服务上下文恢复过滤器
 *
 * <p>高优先级从请求头恢复 {@code X-Tenant-Id} 与 {@code X-Trace-Id}，
 * 并在 {@code finally} 块中强制清理 ThreadLocal 与 MDC，防止 Tomcat 线程池复用引发跨租户串号。</p>
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class CloudContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain) throws ServletException, IOException {
        String traceId = request.getHeader(CloudHeaderConstants.TRACE_ID);
        if (StrUtil.isBlank(traceId)) {
            traceId = IdUtil.fastSimpleUUID();
        }
        MDC.put(CloudHeaderConstants.MDC_TRACE_ID, traceId);
        response.setHeader(CloudHeaderConstants.TRACE_ID, traceId);

        boolean tenantBound = false;
        String tenantHeader = request.getHeader(CloudHeaderConstants.TENANT_ID);
        if (StrUtil.isNotBlank(tenantHeader)) {
            try {
                TenantContext tenantContext = new TenantContext();
                tenantContext.setTenantId(Long.parseLong(tenantHeader.trim()));
                TenantContextHolder.setContext(tenantContext);
                tenantBound = true;
            } catch (NumberFormatException ex) {
                log.warn("忽略非法租户请求头 {}={}", CloudHeaderConstants.TENANT_ID, tenantHeader);
            }
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            if (tenantBound) {
                TenantContextHolder.clear();
            }
            MDC.remove(CloudHeaderConstants.MDC_TRACE_ID);
        }
    }
}
