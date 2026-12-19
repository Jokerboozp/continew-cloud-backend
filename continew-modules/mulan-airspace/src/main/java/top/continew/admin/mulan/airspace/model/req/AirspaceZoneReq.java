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

package top.continew.admin.mulan.airspace.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 空域与电子围栏创建或修改请求参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "空域与电子围栏创建或修改请求参数")
public class AirspaceZoneReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "所属部门 ID")
    private Long deptId;

    @Schema(description = "空域编码", example = "NFZ-WH-001")
    @NotBlank(message = "空域编码不能为空")
    @Length(max = 64, message = "空域编码长度不能超过 {max} 个字符")
    private String zoneCode;

    @Schema(description = "空域名称", example = "核心区禁飞空域")
    @NotBlank(message = "空域名称不能为空")
    @Length(max = 128, message = "空域名称长度不能超过 {max} 个字符")
    private String zoneName;

    @Schema(description = "空域类型（NO_FLY / RESTRICTED / TEMP_CONTROL / ELECTRONIC_FENCE）",
        example = "NO_FLY")
    @NotBlank(message = "空域类型不能为空")
    private String zoneType;

    @Schema(description = "来源类型（CUSTOM / DJI_BUILTIN）", example = "CUSTOM")
    private String sourceType;

    @Schema(description = "PostGIS 多边形 GeoJSON")
    @NotBlank(message = "空域几何 GeoJSON 不能为空")
    private String geomGeoJson;

    @Schema(description = "最低高度限制（米）", example = "0")
    private Double lowerAltM;

    @Schema(description = "最高高度限制（米）", example = "120")
    private Double upperAltM;

    @Schema(description = "高度基准（AGL / ASL）", example = "AGL")
    private String altMode;

    @Schema(description = "进入围栏告警开关", example = "true")
    private Boolean enterAlert;

    @Schema(description = "离开围栏告警开关", example = "false")
    private Boolean leaveAlert;

    @Schema(description = "生效开始时间")
    private LocalDateTime effectiveStart;

    @Schema(description = "生效结束时间")
    private LocalDateTime effectiveEnd;

    @Schema(description = "启用状态（1 启用 2 禁用）", example = "1")
    private Integer status;

    @Schema(description = "备注描述")
    @Length(max = 500, message = "备注长度不能超过 {max} 个字符")
    private String description;
}
