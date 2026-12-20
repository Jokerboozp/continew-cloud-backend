/*
 * Copyright (c) 2026 Jokerboozp
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 */

package top.continew.cloud.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import top.continew.cloud.api.system.feign.RemoteAiAccessApi;

/**
 * AI 对话服务。
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@SpringBootApplication
@EnableConfigurationProperties(AiLimits.class)
@EnableFeignClients(clients = RemoteAiAccessApi.class)
public class AiApplication {

    /**
     * 启动对话服务。
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(AiApplication.class, args);
    }
}
