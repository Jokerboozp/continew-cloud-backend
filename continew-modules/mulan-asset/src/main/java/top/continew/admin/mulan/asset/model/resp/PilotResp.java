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
import java.time.LocalDate;

/**
 * 飞手台账响应参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "飞手台账响应参数")
public class PilotResp extends BaseDetailResp {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "所属部门 ID")
    private Long deptId;

    @Schema(description = "关联系统用户 ID")
    private Long userId;

    @Schema(description = "飞手姓名")
    private String pilotName;

    @Schema(description = "无人机执照编号")
    private String licenseNo;

    @Schema(description = "执照等级")
    private String licenseLevel;

    @Schema(description = "执照到期日期")
    private LocalDate licenseExpireDate;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "启用状态（1 启用 2 禁用）")
    private Integer status;

    @Schema(description = "备注描述")
    private String description;
}
