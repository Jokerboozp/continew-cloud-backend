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

import java.io.Serial;
import java.io.Serializable;

/**
 * 机巢空间覆盖匹配响应参数（PostGIS ST_DWithin 查询结果）
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "机巢空间覆盖匹配响应参数")
public class DockCoverageResp implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 机巢 ID
     */
    @Schema(description = "机巢 ID")
    private Long id;

    /**
     * 所属部门 ID
     */
    @Schema(description = "所属部门 ID")
    private Long deptId;

    /**
     * 机巢序列号
     */
    @Schema(description = "机巢序列号")
    private String dockSn;

    /**
     * 机巢名称
     */
    @Schema(description = "机巢名称")
    private String dockName;

    /**
     * 机巢类型
     */
    @Schema(description = "机巢类型")
    private String dockType;

    /**
     * 服务覆盖半径（米）
     */
    @Schema(description = "服务覆盖半径（米）")
    private Double coverageRadiusM;

    /**
     * 在线状态
     */
    @Schema(description = "在线状态")
    private Integer onlineStatus;

    /**
     * 机巢经度（WGS84）
     */
    @Schema(description = "机巢经度（WGS84）")
    private Double longitude;

    /**
     * 机巢纬度（WGS84）
     */
    @Schema(description = "机巢纬度（WGS84）")
    private Double latitude;

    /**
     * 距目标点的球面直线距离（米）
     */
    @Schema(description = "距目标点的球面直线距离（米）")
    private Double distanceM;
}
