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
import jakarta.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 空域飞行计划审批申报请求参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "空域飞行计划审批申报请求参数")
public class AirspaceApprovalReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "所属部门 ID")
    private Long deptId;

    @Schema(description = "审批单编号（不传时自动生成）")
    @Length(max = 64, message = "审批单编号长度不能超过 {max} 个字符")
    private String approvalCode;

    @Schema(description = "关联任务 ID")
    private Long taskId;

    @Schema(description = "申请人用户 ID")
    private Long applicantId;

    @Schema(description = "申报无人机 ID")
    private Long droneId;

    @Schema(description = "申报飞手 ID")
    private Long pilotId;

    @Schema(description = "申请空域多边形 GeoJSON")
    @NotBlank(message = "申请空域 GeoJSON 不能为空")
    private String applyGeomGeoJson;

    @Schema(description = "申请最低高度（米）", example = "0")
    private Double lowerAltM;

    @Schema(description = "申请最高高度（米）", example = "120")
    private Double upperAltM;

    @Schema(description = "计划起飞时间")
    @NotNull(message = "计划起飞时间不能为空")
    private LocalDateTime planStartTime;

    @Schema(description = "计划结束时间")
    @NotNull(message = "计划结束时间不能为空")
    private LocalDateTime planEndTime;
}
