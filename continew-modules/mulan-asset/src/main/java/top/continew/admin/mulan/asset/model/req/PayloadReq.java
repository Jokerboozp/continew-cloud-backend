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
 * 挂载载荷创建或修改请求参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "挂载载荷创建或修改请求参数")
public class PayloadReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "所属部门 ID")
    private Long deptId;

    @Schema(description = "载荷序列号", example = "PSDK-SPK-001")
    @NotBlank(message = "载荷序列号不能为空")
    @Length(max = 64, message = "载荷序列号长度不能超过 {max} 个字符")
    private String payloadSn;

    @Schema(description = "载荷名称", example = "大疆 PSDK 喊话器")
    @NotBlank(message = "载荷名称不能为空")
    @Length(max = 100, message = "载荷名称长度不能超过 {max} 个字符")
    private String payloadName;

    @Schema(description = "载荷类型", example = "SPEAKER")
    @NotBlank(message = "载荷类型不能为空")
    @Length(max = 32, message = "载荷类型长度不能超过 {max} 个字符")
    private String payloadType;

    @Schema(description = "挂载无人机 ID")
    private Long droneId;

    @Schema(description = "启用状态（1 启用 2 禁用）", example = "1")
    private Integer status;

    @Schema(description = "规格参数 JSON", example = "{}")
    private String specJson;

    @Schema(description = "备注描述")
    @Length(max = 500, message = "备注长度不能超过 {max} 个字符")
    private String description;
}
