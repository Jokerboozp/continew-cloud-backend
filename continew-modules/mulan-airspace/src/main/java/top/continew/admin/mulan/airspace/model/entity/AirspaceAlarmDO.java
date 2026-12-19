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

package top.continew.admin.mulan.airspace.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import top.continew.admin.common.base.model.entity.TenantBaseDO;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 空域安全告警实体（禁飞区闯入、电子围栏、双机碰撞预警）
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@TableName("mulan_airspace_alarm")
public class AirspaceAlarmDO extends TenantBaseDO {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 所属部门 ID
     */
    private Long deptId;

    /**
     * 告警编号
     */
    private String alarmCode;

    /**
     * 告警类型（NO_FLY / RESTRICTED / TEMP_CONTROL / ELECTRONIC_FENCE / COLLISION）
     */
    private String alarmType;

    /**
     * 关联空域/围栏 ID
     */
    private Long zoneId;

    /**
     * 触发无人机编号
     */
    private String droneCode;

    /**
     * 对端无人机编号（防碰撞告警场景）
     */
    private String peerDroneCode;

    /**
     * 关联飞行架次 ID
     */
    private Long sortieId;

    /**
     * 告警位置 PointZ GeoJSON（由 Mapper XML 读写）
     */
    @TableField(exist = false)
    private String locationGeoJson;

    /**
     * 双机三维空间直线距离（米）
     */
    private Double distance3dM;

    /**
     * 严重级别（1 低 2 中 3 高）
     */
    private Integer severity;

    /**
     * 告警内容描述
     */
    private String alarmMessage;

    /**
     * 是否已处置
     */
    private Boolean handled;

    /**
     * 处置人用户 ID
     */
    private Long handledBy;

    /**
     * 处置时间
     */
    private LocalDateTime handledAt;
}
