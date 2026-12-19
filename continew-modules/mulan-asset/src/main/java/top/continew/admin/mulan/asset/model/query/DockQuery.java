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

package top.continew.admin.mulan.asset.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import top.continew.starter.data.annotation.Query;
import top.continew.starter.data.enums.QueryType;

import java.io.Serial;
import java.io.Serializable;

/**
 * 机巢台账查询条件
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "机巢台账查询条件")
public class DockQuery implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 关键词（匹配机巢编号、名称、型号）
     */
    @Schema(description = "关键词")
    @Query(columns = {"dock_sn", "dock_name", "model_code"}, type = QueryType.LIKE)
    private String keyword;

    /**
     * 所属部门 ID
     */
    @Schema(description = "所属部门 ID")
    @Query(type = QueryType.EQ)
    private Long deptId;

    /**
     * 机巢类型（FIXED / MOBILE）
     */
    @Schema(description = "机巢类型（FIXED / MOBILE）")
    @Query(type = QueryType.EQ)
    private String dockType;

    /**
     * 在线状态（0 离线 1 在线）
     */
    @Schema(description = "在线状态（0 离线 1 在线）")
    @Query(type = QueryType.EQ)
    private Integer onlineStatus;

    /**
     * 启用状态（1 启用 2 禁用）
     */
    @Schema(description = "启用状态（1 启用 2 禁用）")
    @Query(type = QueryType.EQ)
    private Integer status;
}
