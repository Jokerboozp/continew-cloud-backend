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

package top.continew.admin.mulan.asset.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;

/**
 * 航线台账创建或修改请求参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "航线台账创建或修改请求参数")
public class RouteReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "所属部门 ID")
    private Long deptId;

    @Schema(description = "航线编码", example = "RT-WATER-001")
    @NotBlank(message = "航线编码不能为空")
    @Length(max = 64, message = "航线编码长度不能超过 {max} 个字符")
    private String routeCode;

    @Schema(description = "航线名称", example = "东湖绿道例行巡检航线")
    @NotBlank(message = "航线名称不能为空")
    @Length(max = 128, message = "航线名称长度不能超过 {max} 个字符")
    private String routeName;

    @Schema(description = "航线来源（DJI_CLOUD / GEOJSON / KML）", example = "DJI_CLOUD")
    private String routeSource;

    @Schema(description = "大疆上云 API 2 工作空间 UUID")
    @Length(max = 64, message = "工作空间 UUID 长度不能超过 {max} 个字符")
    private String fhWorkspaceId;

    @Schema(description = "大疆上云 API 2 航线 UUID")
    @Length(max = 64, message = "航线 UUID 长度不能超过 {max} 个字符")
    private String fhWaylineId;

    @Schema(description = "航线 KMZ 对象键")
    @Length(max = 500, message = "KMZ 对象键长度不能超过 {max} 个字符")
    private String kmzObjectKey;

    @Schema(description = "航线 LineString/LineStringZ GeoJSON（提交后由 PostGIS 自动计算航点数与航程）")
    private String geomGeoJson;

    @Schema(description = "预计飞行时长（秒）", example = "900")
    private Integer estimatedDurationSec;

    @Schema(description = "启用状态（1 启用 2 禁用）", example = "1")
    private Integer status;

    @Schema(description = "扩展属性 JSON", example = "{}")
    private String extJson;

    @Schema(description = "备注描述")
    @Length(max = 500, message = "备注长度不能超过 {max} 个字符")
    private String description;
}
