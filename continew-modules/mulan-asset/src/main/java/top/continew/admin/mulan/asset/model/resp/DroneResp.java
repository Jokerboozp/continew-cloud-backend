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
 * 无人机台账响应参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "无人机台账响应参数")
public class DroneResp extends BaseDetailResp {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "所属部门 ID")
    private Long deptId;

    @Schema(description = "无人机序列号")
    private String droneSn;

    @Schema(description = "无人机编号")
    private String droneCode;

    @Schema(description = "无人机名称")
    private String droneName;

    @Schema(description = "设备型号编码")
    private String modelCode;

    @Schema(description = "关联机巢 ID")
    private Long dockId;

    @Schema(description = "默认飞手 ID")
    private Long pilotId;

    @Schema(description = "绑定遥控器 SN")
    private String controlId;

    @Schema(description = "大疆上云 API 2 工作空间 UUID")
    private String fhWorkspaceId;

    @Schema(description = "在线状态（0 离线 1 在线）")
    private Integer onlineStatus;

    @Schema(description = "启用状态（1 启用 2 禁用）")
    private Integer status;

    @Schema(description = "扩展属性 JSON")
    private String extJson;

    @Schema(description = "备注描述")
    private String description;
}
