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

package top.continew.admin.mulan.asset;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
import top.continew.starter.extension.crud.annotation.EnableCrudApi;
import top.continew.starter.web.annotation.EnableGlobalResponse;

/**
 * 木兰低空平台 - 低空资源台账微服务启动类
 *
 * @author ContiNew Cloud
 * @since 1.0.0
 */
@EnableCrudApi
@EnableDiscoveryClient
@EnableGlobalResponse
@EnableAsync(proxyTargetClass = true)
@EnableFeignClients(basePackages = "top.continew.cloud.api")
@MapperScan("top.continew.admin.mulan.asset.**.mapper")
@SpringBootApplication(
    scanBasePackages = {"top.continew.admin.mulan.asset", "top.continew.admin.common"})
public class MulanAssetApplication {

    public static void main(String[] args) {
        SpringApplication.run(MulanAssetApplication.class, args);
    }
}
