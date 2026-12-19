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

package top.continew.cloud.api.mulan.constant;

/**
 * 木兰低空平台异步事件总线主题与路由键规范（RabbitMQ / RocketMQ 通用契约）
 * <p>
 * 用于跨库业务解耦与最终一致性（替代跨服务同步强事务）：
 * {@code mulan-task} 派单 -> {@code mulan-iot} 指令下发 -> {@code mulan-airspace} 围栏告警回写。
 * </p>
 *
 * @author ContiNew Cloud
 * @since 1.0.0
 */
public final class MulanEventTopics {

    /**
     * 统一领域事件交换机
     */
    public static final String DOMAIN_EXCHANGE = "mulan.domain.events";

    /**
     * 死信交换机（消费重试耗尽后自动转入死信队列人工/定时补偿）
     */
    public static final String DLX_EXCHANGE = "mulan.domain.dlx";

    /**
     * 工单派发事件（mulan-task -> mulan-iot）
     */
    public static final String TASK_ORDER_DISPATCHED = "mulan.task.order.dispatched";

    /**
     * 无人机指令执行回执事件（mulan-iot -> mulan-task）
     */
    public static final String IOT_COMMAND_ACK = "mulan.iot.command.ack";

    /**
     * 空域/电子围栏安全告警事件（mulan-airspace -> mulan-task / continew-system）
     */
    public static final String AIRSPACE_ALARM_TRIGGERED = "mulan.airspace.alarm.triggered";

    /**
     * 跨服务审计日志异步上报事件（全微服务 -> continew-system）
     */
    public static final String SYSTEM_AUDIT_LOG = "continew.system.audit.log";

    private MulanEventTopics() {
    }
}
