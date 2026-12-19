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

package top.continew.cloud.common.web.autoconfigure;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.filter.SaServletFilter;
import cn.dev33.satoken.same.SaSameUtil;
import cn.dev33.satoken.stp.StpInterface;
import cn.hutool.json.JSONUtil;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import top.continew.cloud.api.system.feign.RemoteDictApi;
import top.continew.cloud.api.system.feign.RemoteLogApi;
import top.continew.cloud.api.system.feign.RemoteUserApi;
import top.continew.cloud.common.core.model.CloudResult;
import top.continew.cloud.common.web.crane4j.RedisDictContainer;
import top.continew.cloud.common.web.crane4j.RemoteUserNameContainer;
import top.continew.cloud.common.web.datapermission.CloudRedisDataPermissionProvider;
import top.continew.cloud.common.web.filter.CloudContextFilter;
import top.continew.cloud.common.web.idempotent.IdempotentAspect;
import top.continew.cloud.common.web.lock.DistributedLockAspect;
import top.continew.cloud.common.web.log.AsyncRemoteLogDao;
import top.continew.cloud.common.web.security.CloudRedisStpInterface;
import top.continew.starter.extension.datapermission.provider.DataPermissionUserDataProvider;
import top.continew.starter.log.dao.LogDao;

/**
 * Servlet 微服务公共自动配置
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(CloudWebProperties.class)
public class CloudWebAutoConfiguration {

    /**
     * 注册租户与链路追踪上下文恢复过滤器
     *
     * @return 上下文过滤器
     */
    @Bean
    @ConditionalOnMissingBean
    public CloudContextFilter cloudContextFilter() {
        return new CloudContextFilter();
    }

    /**
     * 注册 Same-Token 双向防绕过过滤器（禁止绕过网关直连内网服务端口）
     *
     * @param properties 配置属性
     * @return SaServletFilter 实例
     */
    @Bean
    @ConditionalOnMissingBean(name = "cloudSameTokenFilter")
    @ConditionalOnProperty(prefix = "continew.cloud.web", name = "same-token-enabled",
        havingValue = "true", matchIfMissing = true)
    public SaServletFilter cloudSameTokenFilter(CloudWebProperties properties) {
        String[] excludes = properties.getSameTokenExcludes().toArray(new String[0]);
        return new SaServletFilter()
            .addInclude("/**")
            .addExclude(excludes)
            .setAuth(obj -> SaSameUtil.checkCurrentRequestToken())
            .setError(e -> {
                SaHolder.getResponse()
                    .setStatus(HttpStatus.FORBIDDEN.value())
                    .setHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8");
                return JSONUtil.toJsonStr(CloudResult.fail("403", "禁止绕过网关直连内部微服务"));
            });
    }

    /**
     * 注册基于共享 Redis Session 的零 RPC 权限与角色认证实现（continew-system 保留自有实现）
     *
     * @return StpInterface 实例
     */
    @Bean
    @ConditionalOnMissingBean(StpInterface.class)
    public StpInterface cloudRedisStpInterface() {
        return new CloudRedisStpInterface();
    }

    /**
     * 注册基于共享 Redis Session 的零 RPC 数据权限提供者（continew-system 保留自有实现）
     *
     * @return 数据权限提供者
     */
    @Bean
    @ConditionalOnMissingBean(DataPermissionUserDataProvider.class)
    public DataPermissionUserDataProvider cloudRedisDataPermissionProvider() {
        return new CloudRedisDataPermissionProvider();
    }

    /**
     * 注册跨服务用户姓名 Crane4j 批量填充容器（Caffeine + 批量 Feign）
     *
     * @param remoteUserApi 远程用户 Feign 客户端
     * @param properties    配置属性
     * @return 容器实例
     */
    @Bean
    @ConditionalOnBean(RemoteUserApi.class)
    @ConditionalOnMissingBean
    public RemoteUserNameContainer remoteUserNameContainer(RemoteUserApi remoteUserApi,
        CloudWebProperties properties) {
        return new RemoteUserNameContainer(
            remoteUserApi,
            properties.getUserNameCacheTtlSeconds(),
            properties.getUserNameCacheMaxSize());
    }

    /**
     * 注册基于共享 Redis 的 Crane4j 字典翻译容器
     *
     * @param stringRedisTemplate Redis 模板
     * @param remoteDictApi       远程字典 Feign 客户端（可选，缓存未命中时回源）
     * @return 容器实例
     */
    @Bean
    @ConditionalOnBean(StringRedisTemplate.class)
    @ConditionalOnMissingBean
    public RedisDictContainer redisDictContainer(StringRedisTemplate stringRedisTemplate,
        ObjectProvider<RemoteDictApi> remoteDictApi) {
        return new RedisDictContainer(stringRedisTemplate, remoteDictApi.getIfAvailable());
    }

    /**
     * 注册分布式异步批量操作日志上报实现（continew-system 保留本地 DatabaseLogDao）
     *
     * @param remoteLogApi 远程日志 Feign 客户端
     * @param properties   配置属性
     * @return LogDao 实例
     */
    @Bean
    @ConditionalOnBean(RemoteLogApi.class)
    @ConditionalOnMissingBean(LogDao.class)
    public LogDao asyncRemoteLogDao(RemoteLogApi remoteLogApi, CloudWebProperties properties) {
        return new AsyncRemoteLogDao(
            remoteLogApi,
            properties.getLogBatchSize(),
            properties.getLogQueueCapacity());
    }

    /**
     * 注册基于 Redisson 的分布式幂等防重切面
     *
     * @param redissonClient Redisson 客户端
     * @return 幂等切面
     */
    @Bean
    @ConditionalOnBean(RedissonClient.class)
    @ConditionalOnMissingBean
    public IdempotentAspect idempotentAspect(RedissonClient redissonClient) {
        return new IdempotentAspect(redissonClient);
    }

    /**
     * 注册基于 Redisson 的分布式互斥锁切面
     *
     * @param redissonClient Redisson 客户端
     * @return 分布式锁切面
     */
    @Bean
    @ConditionalOnBean(RedissonClient.class)
    @ConditionalOnMissingBean
    public DistributedLockAspect distributedLockAspect(RedissonClient redissonClient) {
        return new DistributedLockAspect(redissonClient);
    }
}
