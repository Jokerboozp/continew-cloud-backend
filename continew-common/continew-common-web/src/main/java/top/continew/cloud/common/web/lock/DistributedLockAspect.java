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

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import top.continew.starter.core.exception.BusinessException;

import java.lang.reflect.Method;

/**
 * 基于 Redisson 的分布式互斥锁切面
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class DistributedLockAspect {

    private static final ExpressionParser PARSER = new SpelExpressionParser();
    private static final DefaultParameterNameDiscoverer NAME_DISCOVERER =
        new DefaultParameterNameDiscoverer();

    private final RedissonClient redissonClient;

    /**
     * 环绕拦截带 {@link DistributedLock} 注解的方法
     *
     * @param joinPoint       切点
     * @param distributedLock 分布式锁注解
     * @return 方法返回值
     * @throws Throwable 业务异常
     */
    @Around("@annotation(distributedLock)")
    public Object around(ProceedingJoinPoint joinPoint, DistributedLock distributedLock)
        throws Throwable {
        String lockKey = resolveLockKey(joinPoint, distributedLock);
        RLock lock = redissonClient.getLock(lockKey);
        boolean locked;
        if (distributedLock.leaseTime() > 0) {
            locked = lock.tryLock(distributedLock.waitTime(), distributedLock.leaseTime(),
                distributedLock.timeUnit());
        } else {
            locked = lock.tryLock(distributedLock.waitTime(), distributedLock.timeUnit());
        }
        if (!locked) {
            log.debug("未获取到分布式锁: lockKey={}", lockKey);
            if (distributedLock.failFast()) {
                throw new BusinessException(distributedLock.message());
            }
            return null;
        }
        try {
            return joinPoint.proceed();
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private String resolveLockKey(ProceedingJoinPoint joinPoint, DistributedLock distributedLock) {
        String rawKey = distributedLock.key();
        if (!rawKey.contains("#")) {
            return distributedLock.prefix() + rawKey;
        }
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        EvaluationContext context = new StandardEvaluationContext();
        String[] paramNames = NAME_DISCOVERER.getParameterNames(method);
        Object[] args = joinPoint.getArgs();
        if (paramNames != null) {
            for (int i = 0; i < paramNames.length && i < args.length; i++) {
                context.setVariable(paramNames[i], args[i]);
            }
        }
        Object evaluated = PARSER.parseExpression(rawKey).getValue(context);
        return distributedLock.prefix() + (evaluated == null ? "null" : String.valueOf(evaluated));
    }
}
