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

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;

/**
 * 立体双高程点位空域冲突检测请求参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "立体双高程点位空域冲突检测请求参数")
public class AirspacePointCheckReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "经度（WGS84）", example = "114.3055")
    @NotNull(message = "经度不能为空")
    @DecimalMin(value = "-180.0", message = "经度必须在 [-180, 180] 范围内")
    @DecimalMax(value = "180.0", message = "经度必须在 [-180, 180] 范围内")
    private Double longitude;

    @Schema(description = "纬度（WGS84）", example = "30.5928")
    @NotNull(message = "纬度不能为空")
    @DecimalMin(value = "-90.0", message = "纬度必须在 [-90, 90] 范围内")
    @DecimalMax(value = "90.0", message = "纬度必须在 [-90, 90] 范围内")
    private Double latitude;

    @Schema(description = "海拔高度 ASL（米）", example = "125.0")
    private Double altAslM;

    @Schema(description = "相对地面高度 AGL（米）", example = "80.0")
    private Double altRelM;
}
