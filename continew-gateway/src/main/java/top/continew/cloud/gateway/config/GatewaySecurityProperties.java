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

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 网关安全白名单配置
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "continew.gateway.security")
public class GatewaySecurityProperties {

    /**
     * 免登录校验白名单路径
     */
    private List<String> excludes = new ArrayList<>(List.of(
        "/api/auth/**",
        "/api/captcha/**",
        "/api/common/option/**",
        "/doc.html",
        "/v3/api-docs/**",
        "/*/v3/api-docs/**",
        "/webjars/**",
        "/favicon.ico",
        "/actuator/health"));
}
