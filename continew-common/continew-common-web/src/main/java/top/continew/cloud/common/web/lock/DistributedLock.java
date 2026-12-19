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

package top.continew.cloud.common.web.lock;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

/**
 * 基于 Redisson 的分布式互斥锁注解
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DistributedLock {

    /**
     * 锁键前缀
     *
     * @return 键前缀
     */
    String prefix() default "lock:";

    /**
     * 锁键（支持 SpEL 表达式，如 {@code #req.code}）
     *
     * @return 锁键表达式
     */
    String key();

    /**
     * 获取锁最大等待时间
     *
     * @return 等待时间
     */
    long waitTime() default 3L;

    /**
     * 锁自动释放时间（&lt;= 0 时启用 Redisson 看门狗自动续期）
     *
     * @return 租期时间
     */
    long leaseTime() default -1L;

    /**
     * 时间单位
     *
     * @return 时间单位
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 获取锁失败时是否抛出业务异常（false 时直接返回 null）
     *
     * @return true 表示快速失败抛异常
     */
    boolean failFast() default true;

    /**
     * 获取锁失败时的提示消息
     *
     * @return 提示消息
     */
    String message() default "系统繁忙，请稍后再试";
}
