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

package top.continew.cloud.common.core.constant;

/**
 * 微服务请求头与内部路径常量
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
public final class CloudHeaderConstants {

    /**
     * 认证请求头
     */
    public static final String AUTHORIZATION = "Authorization";

    /**
     * 多租户请求头
     */
    public static final String TENANT_ID = "X-Tenant-Id";

    /**
     * 分布式链路追踪请求头
     */
    public static final String TRACE_ID = "X-Trace-Id";

    /**
     * MDC 链路追踪键名
     */
    public static final String MDC_TRACE_ID = "traceId";

    /**
     * 内部 Feign 接口路径前缀（网关层严格禁止公网访问）
     */
    public static final String INNER_PATH_PREFIX = "/inner/";

    /**
     * 内部 Feign 接口路径匹配模式
     */
    public static final String INNER_PATH_PATTERN = "/inner/**";

    private CloudHeaderConstants() {
    }
}
