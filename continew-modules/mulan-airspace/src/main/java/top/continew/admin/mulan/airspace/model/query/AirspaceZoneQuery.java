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

package top.continew.admin.mulan.airspace.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import top.continew.starter.data.annotation.Query;
import top.continew.starter.data.enums.QueryType;

import java.io.Serial;
import java.io.Serializable;

/**
 * 空域与电子围栏查询条件
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "空域与电子围栏查询条件")
public class AirspaceZoneQuery implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "关键词（匹配空域编码、名称）")
    @Query(columns = {"zone_code", "zone_name"}, type = QueryType.LIKE)
    private String keyword;

    @Schema(description = "所属部门 ID")
    @Query(type = QueryType.EQ)
    private Long deptId;

    @Schema(description = "空域类型（NO_FLY / RESTRICTED / TEMP_CONTROL / ELECTRONIC_FENCE）")
    @Query(type = QueryType.EQ)
    private String zoneType;

    @Schema(description = "来源类型（CUSTOM / DJI_BUILTIN）")
    @Query(type = QueryType.EQ)
    private String sourceType;

    @Schema(description = "启用状态（1 启用 2 禁用）")
    @Query(type = QueryType.EQ)
    private Integer status;
}
