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
import top.continew.admin.mulan.asset.model.entity.LandmarkDO;

/**
 * 空间地标与行业要素 Mapper（含 PostGIS 几何读写与机巢覆盖范围裁剪）
 *
 * @author mulan
 * @since 4.2.0
 */
public interface LandmarkMapper extends DataPermissionMapper<LandmarkDO> {

    /**
     * 通过 GeoJSON 更新空间地标 PostGIS 几何
     *
     * @param id          要素 ID
     * @param geomGeoJson GeoJSON 几何文本
     * @return 更新行数
     */
    int updateGeometry(@Param("id") Long id, @Param("geomGeoJson") String geomGeoJson);

    /**
     * 查询空间地标的 GeoJSON 文本
     *
     * @param id 要素 ID
     * @return GeoJSON 文本
     */
    String selectGeomGeoJsonById(@Param("id") Long id);

    /**
     * PostGIS 空间裁剪：使用指定机巢的球面覆盖圆裁剪地标/河道/林区几何，返回相交部分 GeoJSON
     *
     * @param landmarkId 要素 ID（如河道/林区）
     * @param dockId     机巢 ID
     * @return 裁剪后的覆盖区域 GeoJSON（不相交时返回 null）
     */
    String clipByDockCoverage(@Param("landmarkId") Long landmarkId, @Param("dockId") Long dockId);
}
