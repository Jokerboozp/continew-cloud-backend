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

package top.continew.admin.mulan.iot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 木兰物联与流媒体基础设施配置属性
 *
 * @author mulan
 * @since 4.2.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "mulan")
public class MulanIotProperties {

    /**
     * EMQX 5.x 实时总线配置
     */
    private Emqx emqx = new Emqx();

    /**
     * 大疆上云 API 2 配置
     */
    private Dji dji = new Dji();

    /**
     * 单节点 ZLMediaKit 配置
     */
    private Zlm zlm = new Zlm();

    /**
     * 洪瑞 AI 旁路识别配置
     */
    private Ai ai = new Ai();

    /**
     * EMQX 配置项
     *
     * @author mulan
     * @since 4.2.0
     */
    @Data
    public static class Emqx {

        private boolean enabled;
        private String brokerUrl;
        private String wsUrl;
        private String apiUrl;
        private String apiKey;
        private String apiSecret;
        private String serviceUsername;
        private String servicePassword;
    }

    /**
     * 大疆上云 API 2 配置项
     *
     * @author mulan
     * @since 4.2.0
     */
    @Data
    public static class Dji {

        private boolean enabled;
        private String gatewayUrl;
        private String wsUrl;
        private String emqxBrokerUrl;
        private String apiToken;
    }

    /**
     * ZLMediaKit 配置项
     *
     * @author mulan
     * @since 4.2.0
     */
    @Data
    public static class Zlm {

        private boolean enabled;
        private String apiUrl;
        private String apiSecret;
        private String hookSecret;
    }

    /**
     * 洪瑞 AI 配置项
     *
     * @author mulan
     * @since 4.2.0
     */
    @Data
    public static class Ai {

        private boolean enabled;
        private String baseUrl;
    }
}
