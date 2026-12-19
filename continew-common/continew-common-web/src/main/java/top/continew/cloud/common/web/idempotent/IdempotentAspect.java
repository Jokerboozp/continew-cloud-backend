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

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import top.continew.cloud.common.core.constant.CloudHeaderConstants;
import top.continew.starter.core.exception.BusinessException;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Arrays;

/**
 * 分布式接口幂等防重切面
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class IdempotentAspect {

    private static final String IDEMPOTENCY_KEY_HEADER = "X-Idempotency-Key";
    private static final ExpressionParser PARSER = new SpelExpressionParser();
    private static final DefaultParameterNameDiscoverer NAME_DISCOVERER =
        new DefaultParameterNameDiscoverer();

    private final RedissonClient redissonClient;

    /**
     * 环绕拦截带 {@link Idempotent} 注解的方法
     *
     * @param joinPoint  切点
     * @param idempotent 幂等注解
     * @return 方法返回值
     * @throws Throwable 业务异常
     */
    @Around("@annotation(idempotent)")
    public Object around(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        String key = resolveKey(joinPoint, idempotent);
        RBucket<String> bucket = redissonClient.getBucket(key);
        Duration ttl = Duration.ofMillis(idempotent.timeUnit().toMillis(idempotent.timeout()));
        boolean acquired = bucket.setIfAbsent("1", ttl);
        if (!acquired) {
            log.warn("触发分布式幂等拦截: key={}", key);
            throw new BusinessException(idempotent.message());
        }
        try {
            return joinPoint.proceed();
        } catch (Throwable ex) {
            if (idempotent.releaseOnException()) {
                bucket.delete();
            }
            throw ex;
        }
    }

    private String resolveKey(ProceedingJoinPoint joinPoint, Idempotent idempotent) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String methodSig = method.getDeclaringClass().getSimpleName() + "#" + method.getName();

        if (StrUtil.isNotBlank(idempotent.key())) {
            String evaluated = evalSpel(idempotent.key(), method, joinPoint.getArgs());
            return idempotent.prefix() + methodSig + ":" + evaluated;
        }

        ServletRequestAttributes attrs =
            (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            String headerKey = request.getHeader(IDEMPOTENCY_KEY_HEADER);
            if (StrUtil.isNotBlank(headerKey)) {
                return idempotent.prefix() + methodSig + ":" + headerKey;
            }
            String token = StrUtil
                .blankToDefault(request.getHeader(CloudHeaderConstants.AUTHORIZATION), "anon");
            String raw = token + "|" + request.getRequestURI() + "|"
                + Arrays.deepToString(joinPoint.getArgs());
            return idempotent.prefix() + methodSig + ":" + DigestUtil.md5Hex(raw);
        }
        return idempotent.prefix() + methodSig + ":"
            + DigestUtil.md5Hex(Arrays.deepToString(joinPoint.getArgs()));
    }

    private String evalSpel(String expression, Method method, Object[] args) {
        if (!expression.contains("#")) {
            return expression;
        }
        EvaluationContext context = new StandardEvaluationContext();
        String[] paramNames = NAME_DISCOVERER.getParameterNames(method);
        if (paramNames != null) {
            for (int i = 0; i < paramNames.length && i < args.length; i++) {
                context.setVariable(paramNames[i], args[i]);
            }
        }
        Object val = PARSER.parseExpression(expression).getValue(context);
        return val == null ? "null" : String.valueOf(val);
    }
}
