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
import top.continew.admin.mulan.asset.model.entity.RouteDO;

import java.util.List;

/**
 * 航线台账 Mapper（含 PostGIS LineStringZ 写入、航程自动测算与空间相交检索）
 *
 * @author mulan
 * @since 4.2.0
 */
public interface RouteMapper extends DataPermissionMapper<RouteDO> {

    /**
     * 通过 GeoJSON 更新航线 PostGIS 3D 几何，并自动测算航点数与球面长度（米）
     *
     * @param id          航线 ID
     * @param geomGeoJson LineString / LineStringZ GeoJSON
     * @return 更新行数
     */
    int updateRouteGeometryAndMetrics(@Param("id") Long id,
        @Param("geomGeoJson") String geomGeoJson);

    /**
     * 查询航线 GeoJSON
     *
     * @param id 航线 ID
     * @return GeoJSON 文本
     */
    String selectGeomGeoJsonById(@Param("id") Long id);

    /**
     * PostGIS 空间查询：检索与指定区域多边形 GeoJSON 相交的启用航线 ID 列表
     *
     * @param regionGeoJson 区域多边形 GeoJSON
     * @return 相交航线 ID 列表
     */
    List<Long> selectIntersectingRouteIds(@Param("regionGeoJson") String regionGeoJson);
}
