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
import java.time.LocalDate;

/**
 * 飞手台账实体
 *
 * @author mulan
 * @since 4.2.0
 */
@Data
@TableName("mulan_pilot")
public class PilotDO extends TenantBaseDO {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 所属部门 ID
     */
    private Long deptId;

    /**
     * 关联系统用户 ID
     */
    private Long userId;

    /**
     * 飞手姓名
     */
    private String pilotName;

    /**
     * 无人机执照编号
     */
    private String licenseNo;

    /**
     * 执照等级（VLOS / BVLOS / INSTRUCTOR）
     */
    private String licenseLevel;

    /**
     * 执照到期日期
     */
    private LocalDate licenseExpireDate;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 启用状态（1 启用 2 禁用）
     */
    private Integer status;

    /**
     * 备注描述
     */
    private String description;
}
