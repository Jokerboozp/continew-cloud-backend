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

package top.continew.admin.mulan.asset.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import top.continew.admin.common.base.model.entity.TenantBaseDO;

import java.io.Serial;

/**
 * 航线台账实体
 *
 * @author mulan
 * @since 4.2.0
 */
@Data
@TableName("mulan_route")
public class RouteDO extends TenantBaseDO {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 所属部门 ID
     */
    private Long deptId;

    /**
     * 航线编码
     */
    private String routeCode;

    /**
     * 航线名称
     */
    private String routeName;

    /**
     * 航线来源（DJI_CLOUD / GEOJSON / KML）
     */
    private String routeSource;

    /**
     * 大疆上云 API 2 工作空间 UUID
     */
    private String fhWorkspaceId;

    /**
     * 大疆上云 API 2 航线 UUID
     */
    private String fhWaylineId;

    /**
     * 航线 KMZ 对象键
     */
    private String kmzObjectKey;

    /**
     * PostGIS LineStringZ GeoJSON（由 RouteMapper XML 使用 PostGIS 原生函数读写）
     */
    @TableField(exist = false)
    private String geomGeoJson;

    /**
     * 航点总数
     */
    private Integer waypointCount;

    /**
     * 航线总长度（米）
     */
    private Double lengthM;

    /**
     * 预计飞行时长（秒）
     */
    private Integer estimatedDurationSec;

    /**
     * 启用状态（1 启用 2 禁用）
     */
    private Integer status;

    /**
     * 扩展属性 JSONB
     */
    private String extJson;

    /**
     * 备注描述
     */
    private String description;
}
