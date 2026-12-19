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

import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;

/**
 * 航线或任务区域空域冲突预检请求参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "航线或任务区域空域冲突预检请求参数")
public class AirspaceGeometryCheckReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "待检测航线或区域 GeoJSON")
    @NotBlank(message = "待检测几何 GeoJSON 不能为空")
    private String geomGeoJson;

    @Schema(description = "计划最低飞行高度（米）", example = "0")
    private Double lowerAltM;

    @Schema(description = "计划最高飞行高度（米）", example = "120")
    private Double upperAltM;
}
