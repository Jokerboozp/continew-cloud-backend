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

package top.continew.admin.mulan.airspace.model.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import top.continew.admin.common.base.model.resp.BaseDetailResp;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 空域与电子围栏响应参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "空域与电子围栏响应参数")
public class AirspaceZoneResp extends BaseDetailResp {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "所属部门 ID")
    private Long deptId;

    @Schema(description = "空域编码")
    private String zoneCode;

    @Schema(description = "空域名称")
    private String zoneName;

    @Schema(description = "空域类型")
    private String zoneType;

    @Schema(description = "来源类型")
    private String sourceType;

    @Schema(description = "PostGIS 几何 GeoJSON")
    private String geomGeoJson;

    @Schema(description = "最低高度限制（米）")
    private Double lowerAltM;

    @Schema(description = "最高高度限制（米）")
    private Double upperAltM;

    @Schema(description = "高度基准（AGL / ASL）")
    private String altMode;

    @Schema(description = "进入围栏告警开关")
    private Boolean enterAlert;

    @Schema(description = "离开围栏告警开关")
    private Boolean leaveAlert;

    @Schema(description = "大疆自定义飞行区 ID")
    private String fhAreaId;

    @Schema(description = "大疆同步状态（0 未同步 1 已同步 2 失败）")
    private Integer fhSyncStatus;

    @Schema(description = "大疆最近同步时间")
    private LocalDateTime fhSyncTime;

    @Schema(description = "生效开始时间")
    private LocalDateTime effectiveStart;

    @Schema(description = "生效结束时间")
    private LocalDateTime effectiveEnd;

    @Schema(description = "启用状态（1 启用 2 禁用）")
    private Integer status;

    @Schema(description = "备注描述")
    private String description;
}
