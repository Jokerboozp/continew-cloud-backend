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
 * 空域与电子围栏实体
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@TableName("mulan_airspace_zone")
public class AirspaceZoneDO extends TenantBaseDO {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 所属部门 ID
     */
    private Long deptId;

    /**
     * 空域编码
     */
    private String zoneCode;

    /**
     * 空域名称
     */
    private String zoneName;

    /**
     * 空域类型（NO_FLY / RESTRICTED / TEMP_CONTROL / ELECTRONIC_FENCE）
     */
    private String zoneType;

    /**
     * 来源类型（CUSTOM / DJI_BUILTIN）
     */
    private String sourceType;

    /**
     * PostGIS 几何 GeoJSON（由 Mapper XML 读写）
     */
    @TableField(exist = false)
    private String geomGeoJson;

    /**
     * 最低高度限制（米）
     */
    private Double lowerAltM;

    /**
     * 最高高度限制（米）
     */
    private Double upperAltM;

    /**
     * 高度基准（AGL / ASL）
     */
    private String altMode;

    /**
     * 进入围栏告警开关
     */
    private Boolean enterAlert;

    /**
     * 离开围栏告警开关
     */
    private Boolean leaveAlert;

    /**
     * 大疆自定义飞行区 ID
     */
    private String fhAreaId;

    /**
     * 大疆同步状态（0 未同步 1 已同步 2 失败）
     */
    private Integer fhSyncStatus;

    /**
     * 大疆最近同步时间
     */
    private LocalDateTime fhSyncTime;

    /**
     * 生效开始时间
     */
    private LocalDateTime effectiveStart;

    /**
     * 生效结束时间
     */
    private LocalDateTime effectiveEnd;

    /**
     * 启用状态（1 启用 2 禁用）
     */
    private Integer status;

    /**
     * 备注描述
     */
    private String description;
}
