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

package top.continew.admin.mulan.asset.model.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import top.continew.admin.common.base.model.resp.BaseDetailResp;

import java.io.Serial;

/**
 * 机巢台账响应参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "机巢台账响应参数")
public class DockResp extends BaseDetailResp {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 所属部门 ID
     */
    @Schema(description = "所属部门 ID")
    private Long deptId;

    /**
     * 机巢序列号
     */
    @Schema(description = "机巢序列号")
    private String dockSn;

    /**
     * 机巢名称
     */
    @Schema(description = "机巢名称")
    private String dockName;

    /**
     * 机巢类型（FIXED / MOBILE）
     */
    @Schema(description = "机巢类型（FIXED / MOBILE）")
    private String dockType;

    /**
     * 设备型号编码
     */
    @Schema(description = "设备型号编码")
    private String modelCode;

    /**
     * 大疆上云 API 2 工作空间 UUID
     */
    @Schema(description = "大疆上云 API 2 工作空间 UUID")
    private String fhWorkspaceId;

    /**
     * PostGIS Point GeoJSON
     */
    @Schema(description = "PostGIS Point GeoJSON")
    private String locationGeoJson;

    /**
     * 海拔高度（米）
     */
    @Schema(description = "海拔高度（米）")
    private Double altitudeAslM;

    /**
     * 服务覆盖半径（米）
     */
    @Schema(description = "服务覆盖半径（米）")
    private Double coverageRadiusM;

    /**
     * 在线状态（0 离线 1 在线）
     */
    @Schema(description = "在线状态（0 离线 1 在线）")
    private Integer onlineStatus;

    /**
     * 启用状态（1 启用 2 禁用）
     */
    @Schema(description = "启用状态（1 启用 2 禁用）")
    private Integer status;

    /**
     * 扩展属性 JSON
     */
    @Schema(description = "扩展属性 JSON")
    private String extJson;

    /**
     * 备注描述
     */
    @Schema(description = "备注描述")
    private String description;
}
