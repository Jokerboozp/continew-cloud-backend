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

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.io.Serial;
import java.io.Serializable;

/**
 * 机巢台账创建或修改请求参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "机巢台账创建或修改请求参数")
public class DockReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 所属部门 ID
     */
    @Schema(description = "所属部门 ID", example = "1")
    private Long deptId;

    /**
     * 机巢序列号
     */
    @Schema(description = "机巢序列号", example = "PFDOCK20000001")
    @NotBlank(message = "机巢序列号不能为空")
    @Length(max = 64, message = "机巢序列号长度不能超过 {max} 个字符")
    private String dockSn;

    /**
     * 机巢名称
     */
    @Schema(description = "机巢名称", example = "东湖一号固定机巢")
    @NotBlank(message = "机巢名称不能为空")
    @Length(max = 100, message = "机巢名称长度不能超过 {max} 个字符")
    private String dockName;

    /**
     * 机巢类型（FIXED / MOBILE）
     */
    @Schema(description = "机巢类型（FIXED / MOBILE）", example = "FIXED")
    private String dockType;

    /**
     * 设备型号编码
     */
    @Schema(description = "设备型号编码", example = "DJI-DOCK-2")
    @Length(max = 64, message = "设备型号编码长度不能超过 {max} 个字符")
    private String modelCode;

    /**
     * 大疆上云 API 2 工作空间 UUID
     */
    @Schema(description = "大疆上云 API 2 工作空间 UUID")
    @Length(max = 64, message = "工作空间 UUID 长度不能超过 {max} 个字符")
    private String fhWorkspaceId;

    /**
     * 部署经度（WGS84）
     */
    @Schema(description = "部署经度（WGS84）", example = "114.3055")
    @DecimalMin(value = "-180.0", message = "经度必须在 [-180, 180] 范围内")
    @DecimalMax(value = "180.0", message = "经度必须在 [-180, 180] 范围内")
    private Double longitude;

    /**
     * 部署纬度（WGS84）
     */
    @Schema(description = "部署纬度（WGS84）", example = "30.5928")
    @DecimalMin(value = "-90.0", message = "纬度必须在 [-90, 90] 范围内")
    @DecimalMax(value = "90.0", message = "纬度必须在 [-90, 90] 范围内")
    private Double latitude;

    /**
     * 海拔高度（米）
     */
    @Schema(description = "海拔高度（米）", example = "35.5")
    private Double altitudeAslM;

    /**
     * 服务覆盖半径（米）
     */
    @Schema(description = "服务覆盖半径（米）", example = "5000")
    @Positive(message = "服务覆盖半径必须大于 0")
    private Double coverageRadiusM;

    /**
     * 启用状态（1 启用 2 禁用）
     */
    @Schema(description = "启用状态（1 启用 2 禁用）", example = "1")
    private Integer status;

    /**
     * 扩展属性 JSON
     */
    @Schema(description = "扩展属性 JSON", example = "{}")
    private String extJson;

    /**
     * 备注描述
     */
    @Schema(description = "备注描述")
    @Length(max = 500, message = "备注长度不能超过 {max} 个字符")
    private String description;
}
