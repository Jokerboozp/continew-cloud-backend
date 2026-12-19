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

package top.continew.admin.mulan.asset.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import top.continew.admin.common.base.model.entity.TenantBaseDO;

import java.io.Serial;

/**
 * 无人机台账实体
 *
 * @author mulan
 * @since 4.2.0
 */
@Data
@TableName("mulan_drone")
public class DroneDO extends TenantBaseDO {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 所属部门 ID
     */
    private Long deptId;

    /**
     * 无人机序列号
     */
    private String droneSn;

    /**
     * 无人机编号
     */
    private String droneCode;

    /**
     * 无人机名称
     */
    private String droneName;

    /**
     * 设备型号编码
     */
    private String modelCode;

    /**
     * 关联机巢 ID
     */
    private Long dockId;

    /**
     * 默认飞手 ID
     */
    private Long pilotId;

    /**
     * 绑定遥控器 SN
     */
    private String controlId;

    /**
     * 大疆上云 API 2 工作空间 UUID
     */
    private String fhWorkspaceId;

    /**
     * 在线状态（0 离线 1 在线）
     */
    private Integer onlineStatus;

    /**
     * 启用状态（1 启用 2 禁用）
     */
    private Integer status;

    /**
     * 扩展属性 JSON
     */
    private String extJson;

    /**
     * 备注描述
     */
    private String description;
}
