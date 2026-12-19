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

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.continew.admin.common.base.service.BaseServiceImpl;
import top.continew.admin.mulan.asset.mapper.DockMapper;
import top.continew.admin.mulan.asset.model.entity.DockDO;
import top.continew.admin.mulan.asset.model.query.DockQuery;
import top.continew.admin.mulan.asset.model.req.DockReq;
import top.continew.admin.mulan.asset.model.resp.DockCoverageResp;
import top.continew.admin.mulan.asset.model.resp.DockResp;
import top.continew.admin.mulan.asset.service.DockService;
import top.continew.starter.core.exception.BusinessException;
import top.continew.starter.core.util.validation.CheckUtils;

import java.util.List;

/**
 * 机巢台账业务实现
 *
 * @author mulan
 * @since 5.0.0
 */
@Service
@RequiredArgsConstructor
public class DockServiceImpl
    extends BaseServiceImpl<DockMapper, DockDO, DockResp, DockResp, DockQuery, DockReq>
    implements DockService {

    private static final double DEFAULT_COVERAGE_RADIUS_M = 5000.0;

    @Override
    public void beforeCreate(DockReq req) {
        this.normalizeAndValidate(req, null);
    }

    @Override
    public void afterCreate(DockReq req, DockDO entity) {
        if (req.getLongitude() != null && req.getLatitude() != null) {
            baseMapper.updateLocationPoint(entity.getId(), req.getLongitude(), req.getLatitude());
        }
    }

    @Override
    public void beforeUpdate(DockReq req, Long id) {
        this.normalizeAndValidate(req, id);
    }

    @Override
    public void afterUpdate(DockReq req, DockDO entity) {
        if (req.getLongitude() != null && req.getLatitude() != null) {
            baseMapper.updateLocationPoint(entity.getId(), req.getLongitude(), req.getLatitude());
        }
    }

    @Override
    public DockResp get(Long id) {
        DockResp resp = super.get(id);
        if (resp != null) {
            resp.setLocationGeoJson(baseMapper.selectLocationGeoJsonById(id));
        }
        return resp;
    }

    @Override
    public List<DockCoverageResp> listCoveringDocks(Double longitude,
        Double latitude,
        String dockType) {
        if (longitude == null || latitude == null) {
            throw new BusinessException("目标经纬度不能为空");
        }
        if (longitude < -180.0 || longitude > 180.0) {
            throw new BusinessException("目标经度必须在 [-180, 180] 范围内");
        }
        if (latitude < -90.0 || latitude > 90.0) {
            throw new BusinessException("目标纬度必须在 [-90, 90] 范围内");
        }
        return baseMapper.selectCoveringDocks(longitude, latitude, dockType);
    }

    private void normalizeAndValidate(DockReq req, Long id) {
        CheckUtils.throwIf((req.getLongitude() == null) != (req.getLatitude() == null),
            "机巢经度与纬度必须成对填写");
        CheckUtils.throwIf(baseMapper.lambdaQuery()
            .eq(DockDO::getDockSn, req.getDockSn())
            .ne(id != null, DockDO::getId, id)
            .exists(), "序列号为 [{}] 的机巢已存在", req.getDockSn());
        if (StrUtil.isBlank(req.getDockType())) {
            req.setDockType("FIXED");
        }
        if (req.getCoverageRadiusM() == null) {
            req.setCoverageRadiusM(DEFAULT_COVERAGE_RADIUS_M);
        }
        if (req.getStatus() == null) {
            req.setStatus(1);
        }
        if (StrUtil.isBlank(req.getExtJson())) {
            req.setExtJson("{}");
        }
    }
}
