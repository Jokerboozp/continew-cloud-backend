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
 * 挂载载荷响应参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "挂载载荷响应参数")
public class PayloadResp extends BaseDetailResp {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "所属部门 ID")
    private Long deptId;

    @Schema(description = "载荷序列号")
    private String payloadSn;

    @Schema(description = "载荷名称")
    private String payloadName;

    @Schema(description = "载荷类型")
    private String payloadType;

    @Schema(description = "挂载无人机 ID")
    private Long droneId;

    @Schema(description = "启用状态（1 启用 2 禁用）")
    private Integer status;

    @Schema(description = "规格参数 JSON")
    private String specJson;

    @Schema(description = "备注描述")
    private String description;
}
