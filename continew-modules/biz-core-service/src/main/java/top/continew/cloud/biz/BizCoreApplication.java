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

package top.continew.cloud.biz;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 核心业务微服务模板启动类
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "top.continew.cloud.api")
@MapperScan("top.continew.cloud.biz.mapper")
@SpringBootApplication
public class BizCoreApplication {

    /**
     * 服务主入口
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(BizCoreApplication.class, args);
    }
}
