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
 * 无人机台账创建或修改请求参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "无人机台账创建或修改请求参数")
public class DroneReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 所属部门 ID
     */
    @Schema(description = "所属部门 ID", example = "1")
    private Long deptId;

    /**
     * 无人机序列号
     */
    @Schema(description = "无人机序列号", example = "PFM3TD00000001")
    @NotBlank(message = "无人机序列号不能为空")
    @Length(max = 64, message = "无人机序列号长度不能超过 {max} 个字符")
    private String droneSn;

    /**
     * 无人机编号
     */
    @Schema(description = "无人机编号", example = "UAV-WH-001")
    @NotBlank(message = "无人机编号不能为空")
    @Length(max = 64, message = "无人机编号长度不能超过 {max} 个字符")
    private String droneCode;

    /**
     * 无人机名称
     */
    @Schema(description = "无人机名称", example = "东湖巡检一号机")
    @NotBlank(message = "无人机名称不能为空")
    @Length(max = 100, message = "无人机名称长度不能超过 {max} 个字符")
    private String droneName;

    /**
     * 设备型号编码
     */
    @Schema(description = "设备型号编码", example = "M3TD")
    @Length(max = 64, message = "设备型号编码长度不能超过 {max} 个字符")
    private String modelCode;

    /**
     * 关联机巢 ID
     */
    @Schema(description = "关联机巢 ID")
    private Long dockId;

    /**
     * 默认飞手 ID
     */
    @Schema(description = "默认飞手 ID")
    private Long pilotId;

    /**
     * 绑定遥控器 SN
     */
    @Schema(description = "绑定遥控器 SN")
    @Length(max = 64, message = "遥控器 SN 长度不能超过 {max} 个字符")
    private String controlId;

    /**
     * 大疆上云 API 2 工作空间 UUID
     */
    @Schema(description = "大疆上云 API 2 工作空间 UUID")
    @Length(max = 64, message = "工作空间 UUID 长度不能超过 {max} 个字符")
    private String fhWorkspaceId;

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
