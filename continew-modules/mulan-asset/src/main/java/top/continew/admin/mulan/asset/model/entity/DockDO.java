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
 * 机巢台账实体
 *
 * @author mulan
 * @since 4.2.0
 */
@Data
@TableName("mulan_dock")
public class DockDO extends TenantBaseDO {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 所属部门 ID
     */
    private Long deptId;

    /**
     * 机巢序列号
     */
    private String dockSn;

    /**
     * 机巢名称
     */
    private String dockName;

    /**
     * 机巢类型（FIXED / MOBILE）
     */
    private String dockType;

    /**
     * 设备型号编码
     */
    private String modelCode;

    /**
     * 大疆上云 API 2 工作空间 UUID
     */
    private String fhWorkspaceId;

    /**
     * PostGIS Point GeoJSON（由 DockMapper XML 使用 PostGIS 原生函数读写）
     */
    @TableField(exist = false)
    private String locationGeoJson;

    /**
     * 海拔高度（米）
     */
    private Double altitudeAslM;

    /**
     * 服务覆盖半径（米）
     */
    private Double coverageRadiusM;

    /**
     * 在线状态（0 离线 1 在线）
     */
    private Integer onlineStatus;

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
