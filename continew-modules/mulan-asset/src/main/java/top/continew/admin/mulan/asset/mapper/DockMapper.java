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

package top.continew.admin.mulan.asset.mapper;

import org.apache.ibatis.annotations.Param;
import top.continew.admin.common.base.mapper.DataPermissionMapper;
import top.continew.admin.mulan.asset.model.entity.DockDO;
import top.continew.admin.mulan.asset.model.resp.DockCoverageResp;

import java.util.List;

/**
 * 机巢台账 Mapper（含 PostGIS 空间点位读写与覆盖半径查询）
 *
 * @author mulan
 * @since 4.2.0
 */
public interface DockMapper extends DataPermissionMapper<DockDO> {

    /**
     * 使用 PostGIS 更新机巢点位坐标（WGS84 EPSG:4326）
     *
     * @param id        机巢 ID
     * @param longitude 经度
     * @param latitude  纬度
     * @return 更新行数
     */
    int updateLocationPoint(@Param("id") Long id,
        @Param("longitude") Double longitude,
        @Param("latitude") Double latitude);

    /**
     * 查询机巢点位的 GeoJSON 文本
     *
     * @param id 机巢 ID
     * @return Point GeoJSON
     */
    String selectLocationGeoJsonById(@Param("id") Long id);

    /**
     * PostGIS 空间查询：检索服务覆盖半径包含目标坐标点的启用机巢，按距离升序返回
     *
     * @param longitude 目标经度（WGS84）
     * @param latitude  目标纬度（WGS84）
     * @param dockType  可选机巢类型过滤（FIXED / MOBILE）
     * @return 覆盖目标点的机巢列表（含球面距离）
     */
    List<DockCoverageResp> selectCoveringDocks(@Param("longitude") Double longitude,
        @Param("latitude") Double latitude,
        @Param("dockType") String dockType);
}
