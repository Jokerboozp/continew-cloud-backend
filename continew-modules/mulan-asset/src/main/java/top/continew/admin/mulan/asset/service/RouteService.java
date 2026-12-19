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

package top.continew.admin.mulan.asset.service;

import top.continew.admin.common.base.service.BaseService;
import top.continew.admin.mulan.asset.model.entity.RouteDO;
import top.continew.admin.mulan.asset.model.query.RouteQuery;
import top.continew.admin.mulan.asset.model.req.RouteReq;
import top.continew.admin.mulan.asset.model.resp.RouteResp;
import top.continew.starter.data.service.IService;

import java.util.List;

/**
 * 航线台账业务接口
 *
 * @author mulan
 * @since 5.0.0
 */
public interface RouteService
    extends BaseService<RouteResp, RouteResp, RouteQuery, RouteReq>, IService<RouteDO> {

    /**
     * PostGIS 空间查询：检索与指定区域多边形 GeoJSON 相交的启用航线列表
     *
     * @param regionGeoJson 区域多边形 GeoJSON
     * @return 相交航线列表
     */
    List<RouteResp> listIntersectingRoutes(String regionGeoJson);
}
