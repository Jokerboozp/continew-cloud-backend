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
 * 空间地标与行业要素实体（河道、林区、起降点等 PostGIS 要素）
 *
 * @author mulan
 * @since 4.2.0
 */
@Data
@TableName("mulan_landmark")
public class LandmarkDO extends TenantBaseDO {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 所属部门 ID
     */
    private Long deptId;

    /**
     * 要素编码
     */
    private String landmarkCode;

    /**
     * 要素名称
     */
    private String landmarkName;

    /**
     * 要素分类（RIVER / FOREST_ZONE / POI / LANDING_PAD）
     */
    private String category;

    /**
     * PostGIS 几何 GeoJSON（由 LandmarkMapper XML 使用 PostGIS 原生函数读写）
     */
    @TableField(exist = false)
    private String geomGeoJson;

    /**
     * 要素扩展属性 JSONB
     */
    private String propertiesJson;

    /**
     * 启用状态（1 启用 2 禁用）
     */
    private Integer status;

    /**
     * 备注描述
     */
    private String description;
}
