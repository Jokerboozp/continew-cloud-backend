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

package top.continew.admin.mulan.task.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import top.continew.admin.common.base.model.entity.TenantBaseDO;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 巡检任务实体（底座 + JSONB 场景扩展）
 *
 * @author mulan
 * @since 4.2.0
 */
@Data
@TableName("mulan_task")
public class TaskDO extends TenantBaseDO {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 执行部门 ID
     */
    private Long deptId;

    /**
     * 任务编码
     */
    private String taskCode;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 行业场景（WATER / FORESTRY / TRAFFIC / URBAN / POLICE / EMERGENCY / JOINT）
     */
    private String sceneType;

    /**
     * 任务类型（ROUTINE / SPECIAL / EMERGENCY）
     */
    private String taskType;

    /**
     * 任务状态（DRAFT / UNEXECUTED / EXECUTING / PAUSED / FINISHED / TERMINATED）
     */
    private String status;

    /**
     * 是否需要申请空域
     */
    private Boolean needAirspace;

    /**
     * 关联空域审批 ID
     */
    private Long airspaceApprovalId;

    /**
     * 需求部门 ID 列表 JSON
     */
    private String demandDeptIds;

    /**
     * 计划开始时间
     */
    private LocalDateTime planStartTime;

    /**
     * 计划结束时间
     */
    private LocalDateTime planEndTime;

    /**
     * 实际开始时间
     */
    private LocalDateTime actualStartTime;

    /**
     * 实际结束时间
     */
    private LocalDateTime actualEndTime;

    /**
     * 周期调度规则 JSON
     */
    private String scheduleRuleJson;

    /**
     * 任务区域 PostGIS 几何占位
     */
    private String regionGeom;

    /**
     * 行业场景扩展字段 JSONB
     */
    private String sceneExt;

    /**
     * 备注描述
     */
    private String description;
}
