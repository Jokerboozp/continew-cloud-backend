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
 * 航线台账响应参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "航线台账响应参数")
public class RouteResp extends BaseDetailResp {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "所属部门 ID")
    private Long deptId;

    @Schema(description = "航线编码")
    private String routeCode;

    @Schema(description = "航线名称")
    private String routeName;

    @Schema(description = "航线来源")
    private String routeSource;

    @Schema(description = "大疆上云 API 2 工作空间 UUID")
    private String fhWorkspaceId;

    @Schema(description = "大疆上云 API 2 航线 UUID")
    private String fhWaylineId;

    @Schema(description = "航线 KMZ 对象键")
    private String kmzObjectKey;

    @Schema(description = "PostGIS 航线 GeoJSON")
    private String geomGeoJson;

    @Schema(description = "航点总数")
    private Integer waypointCount;

    @Schema(description = "航线总长度（米）")
    private Double lengthM;

    @Schema(description = "预计飞行时长（秒）")
    private Integer estimatedDurationSec;

    @Schema(description = "启用状态（1 启用 2 禁用）")
    private Integer status;

    @Schema(description = "扩展属性 JSON")
    private String extJson;

    @Schema(description = "备注描述")
    private String description;
}
