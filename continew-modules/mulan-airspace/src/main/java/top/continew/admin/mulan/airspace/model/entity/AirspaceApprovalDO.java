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

package top.continew.admin.mulan.airspace.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import top.continew.admin.common.base.model.entity.TenantBaseDO;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 空域飞行计划审批实体
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@TableName("mulan_airspace_approval")
public class AirspaceApprovalDO extends TenantBaseDO {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 所属部门 ID
     */
    private Long deptId;

    /**
     * 审批单编号
     */
    private String approvalCode;

    /**
     * 关联巡检任务 ID
     */
    private Long taskId;

    /**
     * 申请人用户 ID
     */
    private Long applicantId;

    /**
     * 申报无人机 ID
     */
    private Long droneId;

    /**
     * 申报飞手 ID
     */
    private Long pilotId;

    /**
     * 申请空域多边形 GeoJSON（由 Mapper XML 使用 PostGIS 读写）
     */
    @TableField(exist = false)
    private String applyGeomGeoJson;

    /**
     * 申请最低高度（米）
     */
    private Double lowerAltM;

    /**
     * 申请最高高度（米）
     */
    private Double upperAltM;

    /**
     * 计划起飞时间
     */
    private LocalDateTime planStartTime;

    /**
     * 计划结束时间
     */
    private LocalDateTime planEndTime;

    /**
     * 审批状态（PENDING / APPROVED / REJECTED / REVOKED）
     */
    private String approvalStatus;

    /**
     * 审核人用户 ID
     */
    private Long reviewerId;

    /**
     * 审核意见
     */
    private String reviewComment;

    /**
     * 审核时间
     */
    private LocalDateTime reviewedAt;
}
