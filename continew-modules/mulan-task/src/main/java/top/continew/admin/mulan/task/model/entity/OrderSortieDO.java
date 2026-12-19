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

package top.continew.admin.mulan.task.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import top.continew.admin.common.base.model.entity.TenantBaseDO;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 飞行架次台账实体
 *
 * @author mulan
 * @since 4.2.0
 */
@Data
@TableName("mulan_order_sortie")
public class OrderSortieDO extends TenantBaseDO {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 所属部门 ID
     */
    private Long deptId;

    /**
     * 关联任务 ID
     */
    private Long taskId;

    /**
     * 关联工单 ID
     */
    private Long orderId;

    /**
     * 工单内架次序号
     */
    private Integer sortieNo;

    /**
     * 执飞无人机 ID
     */
    private Long droneId;

    /**
     * 执飞无人机编号
     */
    private String droneCode;

    /**
     * 执飞机巢 ID
     */
    private Long dockId;

    /**
     * 执飞遥控器 SN
     */
    private String rcSn;

    /**
     * 大疆上云飞行任务 UUID
     */
    private String fhFlightTaskId;

    /**
     * 洪瑞 AI 旁路转推通道 UUID
     */
    private String fhLiveSyncUuid;

    /**
     * 手飞推流会话令牌
     */
    private String streamToken;

    /**
     * ZLM 流 ID
     */
    private String streamId;

    /**
     * 主数据源（DJI_CLOUD_V2 / MULAN_APP）
     */
    private String primarySource;

    /**
     * 架次状态（PREPARING / FLYING / PAUSED_HOVER / LANDED / ABORTED）
     */
    private String status;

    /**
     * 准备开始时间
     */
    private LocalDateTime prepareTime;

    /**
     * 物理离地时间
     */
    private LocalDateTime takeoffTime;

    /**
     * 物理降落时间
     */
    private LocalDateTime landTime;

    /**
     * 有效滞空时长（秒）
     */
    private Integer flightDurationSec;

    /**
     * 权威三维飞行里程（米）
     */
    private BigDecimal flightDistanceM;

    /**
     * 备注描述
     */
    private String description;
}
