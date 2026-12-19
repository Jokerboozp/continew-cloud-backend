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

import cn.dev33.satoken.same.SaSameUtil;
import cn.hutool.core.util.StrUtil;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import top.continew.cloud.common.core.constant.CloudHeaderConstants;
import top.continew.starter.extension.tenant.context.TenantContextHolder;

import jakarta.servlet.http.HttpServletRequest;

/**
 * OpenFeign 上下文透传拦截器
 *
 * <p>自动注入 Same-Token 内部调用凭证，并透传租户 ID、认证头与链路 TraceId。</p>
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Slf4j
public class FeignContextInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        // 1. 注入内部调用凭证（通过下游 Same-Token 校验）
        try {
            String sameToken = SaSameUtil.getToken();
            if (StrUtil.isNotBlank(sameToken)) {
                template.header(SaSameUtil.SAME_TOKEN, sameToken);
            }
        } catch (Exception ex) {
            log.debug("跳过 Same-Token 注入（Sa-Token 上下文未就绪）：{}", ex.getMessage());
        }

        // 2. 透传当前租户 ID（优先取 ThreadLocal，兼容定时任务/MQ 等无 Web 请求场景）
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId != null) {
            template.header(CloudHeaderConstants.TENANT_ID, String.valueOf(tenantId));
        }

        // 3. 透传用户认证 Token 与 TraceId
        String traceId = MDC.get(CloudHeaderConstants.MDC_TRACE_ID);
        ServletRequestAttributes attrs =
            (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            String auth = request.getHeader(CloudHeaderConstants.AUTHORIZATION);
            if (StrUtil.isNotBlank(auth)) {
                template.header(CloudHeaderConstants.AUTHORIZATION, auth);
            }
            if (StrUtil.isBlank(traceId)) {
                traceId = request.getHeader(CloudHeaderConstants.TRACE_ID);
            }
        }
        if (StrUtil.isNotBlank(traceId)) {
            template.header(CloudHeaderConstants.TRACE_ID, traceId);
        }
    }
}
