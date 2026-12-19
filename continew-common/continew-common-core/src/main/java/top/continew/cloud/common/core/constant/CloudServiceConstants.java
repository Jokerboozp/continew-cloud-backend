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

package top.continew.cloud.common.core.constant;

/**
 * 微服务名称与缓存常量
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
public final class CloudServiceConstants {

    /**
     * 网关服务名
     */
    public static final String GATEWAY_SERVICE = "continew-gateway";

    /**
     * 系统底座服务名
     */
    public static final String SYSTEM_SERVICE = "continew-system";

    /**
     * 核心业务模板服务名
     */
    public static final String BIZ_CORE_SERVICE = "biz-core-service";

    /**
     * 木兰低空资源台账服务名
     */
    public static final String MULAN_ASSET = "mulan-asset";

    /**
     * 木兰空域管理与围栏服务名
     */
    public static final String MULAN_AIRSPACE = "mulan-airspace";

    /**
     * 木兰飞行任务与架次服务名
     */
    public static final String MULAN_TASK = "mulan-task";

    /**
     * 木兰无人机物联接入服务名
     */
    public static final String MULAN_IOT = "mulan-iot";

    /**
     * Redis 字典缓存前缀（规范：sys:dict:{code}）
     */
    public static final String REDIS_DICT_KEY_PREFIX = "sys:dict:";

    /**
     * Sa-Token Session 中保存的数据权限上下文键
     */
    public static final String DATA_PERMISSION_SESSION_KEY = "DATA_PERMISSION_USER_CONTEXT";

    /**
     * Crane4j 远程用户姓名容器（Caffeine + 批量 Feign）
     */
    public static final String CONTAINER_REMOTE_USER_NAME = "RemoteUserName";

    /**
     * Crane4j Redis 字典容器
     */
    public static final String CONTAINER_REDIS_DICT = "RedisDict";

    private CloudServiceConstants() {
    }
}
