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

package top.continew.cloud.common.web.idempotent;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

/**
 * 分布式接口幂等防重注解（基于 Redisson 实现，支持 {@code X-Idempotency-Key} 与 SpEL）
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {

    /**
     * Redis 键前缀
     *
     * @return 键前缀
     */
    String prefix() default "idempotent:";

    /**
     * SpEL 幂等键表达式（为空时优先取 {@code X-Idempotency-Key} 请求头，再回退请求摘要）
     *
     * @return SpEL 表达式
     */
    String key() default "";

    /**
     * 幂等防重时间窗口
     *
     * @return 过期时间
     */
    long timeout() default 5L;

    /**
     * 时间单位
     *
     * @return 时间单位
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 触发幂等拦截时的提示消息
     *
     * @return 提示消息
     */
    String message() default "请勿重复提交请求";

    /**
     * 业务执行异常时是否释放幂等键，允许客户端重试
     *
     * @return true 表示异常时释放
     */
    boolean releaseOnException() default true;
}
