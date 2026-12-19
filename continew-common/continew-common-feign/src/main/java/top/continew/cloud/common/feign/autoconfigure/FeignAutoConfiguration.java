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

package top.continew.cloud.common.feign.autoconfigure;

import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import top.continew.cloud.common.feign.codec.FeignErrorDecoder;
import top.continew.cloud.common.feign.interceptor.FeignContextInterceptor;

/**
 * OpenFeign 公共自动配置
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@AutoConfiguration
public class FeignAutoConfiguration {

    /**
     * 注册 Feign 上下文透传拦截器
     *
     * @return 拦截器实例
     */
    @Bean
    @ConditionalOnMissingBean
    public RequestInterceptor feignContextInterceptor() {
        return new FeignContextInterceptor();
    }

    /**
     * 注册 Feign 统一错误解码器
     *
     * @return 错误解码器实例
     */
    @Bean
    @ConditionalOnMissingBean
    public ErrorDecoder feignErrorDecoder() {
        return new FeignErrorDecoder();
    }
}
