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

package top.continew.admin.mulan.asset.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.continew.admin.common.base.service.BaseServiceImpl;
import top.continew.admin.mulan.asset.mapper.RouteMapper;
import top.continew.admin.mulan.asset.model.entity.RouteDO;
import top.continew.admin.mulan.asset.model.query.RouteQuery;
import top.continew.admin.mulan.asset.model.req.RouteReq;
import top.continew.admin.mulan.asset.model.resp.RouteResp;
import top.continew.admin.mulan.asset.service.RouteService;
import top.continew.starter.core.util.validation.CheckUtils;

import java.util.Collections;
import java.util.List;

/**
 * 航线台账业务实现（含 PostGIS 航程测算与区域相交检索）
 *
 * @author mulan
 * @since 5.0.0
 */
@Service
@RequiredArgsConstructor
public class RouteServiceImpl
    extends BaseServiceImpl<RouteMapper, RouteDO, RouteResp, RouteResp, RouteQuery, RouteReq>
    implements RouteService {

    @Override
    public void beforeCreate(RouteReq req) {
        this.normalizeAndValidate(req, null);
    }

    @Override
    public void afterCreate(RouteReq req, RouteDO entity) {
        if (StrUtil.isNotBlank(req.getGeomGeoJson())) {
            baseMapper.updateRouteGeometryAndMetrics(entity.getId(), req.getGeomGeoJson());
        }
    }

    @Override
    public void beforeUpdate(RouteReq req, Long id) {
        this.normalizeAndValidate(req, id);
    }

    @Override
    public void afterUpdate(RouteReq req, RouteDO entity) {
        if (StrUtil.isNotBlank(req.getGeomGeoJson())) {
            baseMapper.updateRouteGeometryAndMetrics(entity.getId(), req.getGeomGeoJson());
        }
    }

    @Override
    public RouteResp get(Long id) {
        RouteResp resp = super.get(id);
        if (resp != null) {
            resp.setGeomGeoJson(baseMapper.selectGeomGeoJsonById(id));
        }
        return resp;
    }

    @Override
    public List<RouteResp> listIntersectingRoutes(String regionGeoJson) {
        CheckUtils.throwIfBlank(regionGeoJson, "查询区域 GeoJSON 不能为空");
        List<Long> routeIds = baseMapper.selectIntersectingRouteIds(regionGeoJson);
        if (CollUtil.isEmpty(routeIds)) {
            return Collections.emptyList();
        }
        List<RouteDO> routes = baseMapper.selectByIds(routeIds);
        return BeanUtil.copyToList(routes, RouteResp.class);
    }

    private void normalizeAndValidate(RouteReq req, Long id) {
        CheckUtils.throwIf(baseMapper.lambdaQuery()
            .eq(RouteDO::getRouteCode, req.getRouteCode())
            .ne(id != null, RouteDO::getId, id)
            .exists(), "编码为 [{}] 的航线已存在", req.getRouteCode());
        if (StrUtil.isBlank(req.getRouteSource())) {
            req.setRouteSource("DJI_CLOUD");
        }
        if (req.getStatus() == null) {
            req.setStatus(1);
        }
        if (StrUtil.isBlank(req.getExtJson())) {
            req.setExtJson("{}");
        }
    }
}
