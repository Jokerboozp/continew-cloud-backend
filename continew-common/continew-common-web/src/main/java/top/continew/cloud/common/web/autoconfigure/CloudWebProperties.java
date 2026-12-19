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

package top.continew.cloud.common.web.autoconfigure;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 微服务公共 Web 安全与治理配置属性
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Data
@ConfigurationProperties(prefix = "continew.cloud.web")
public class CloudWebProperties {

    /**
     * 是否强制校验来自网关或 Feign 的 Same-Token（默认开启，防止绕过网关直连内网服务）
     */
    private boolean sameTokenEnabled = true;

    /**
     * 豁免 Same-Token 校验的路径（仅建议保留健康检查与接口文档元数据路径）
     */
    private List<String> sameTokenExcludes = new ArrayList<>(List.of(
        "/actuator/**",
        "/v3/api-docs/**",
        "/doc.html",
        "/webjars/**",
        "/favicon.ico"));

    /**
     * 远程用户姓名本地 Caffeine 缓存过期时间（秒）
     */
    private long userNameCacheTtlSeconds = 60L;

    /**
     * 远程用户姓名本地缓存最大容量
     */
    private long userNameCacheMaxSize = 10_000L;

    /**
     * 异步批量日志上报每批最大条数
     */
    private int logBatchSize = 50;

    /**
     * 异步批量日志队列容量
     */
    private int logQueueCapacity = 2_000;
}
