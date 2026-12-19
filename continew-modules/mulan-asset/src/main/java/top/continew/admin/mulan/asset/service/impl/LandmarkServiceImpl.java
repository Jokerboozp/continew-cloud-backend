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
import top.continew.admin.mulan.asset.mapper.LandmarkMapper;
import top.continew.admin.mulan.asset.model.entity.LandmarkDO;
import top.continew.admin.mulan.asset.model.query.LandmarkQuery;
import top.continew.admin.mulan.asset.model.req.LandmarkReq;
import top.continew.admin.mulan.asset.model.resp.LandmarkCoverageClipResp;
import top.continew.admin.mulan.asset.model.resp.LandmarkResp;
import top.continew.admin.mulan.asset.service.LandmarkService;
import top.continew.starter.core.exception.BusinessException;
import top.continew.starter.core.util.validation.CheckUtils;

/**
 * 空间地标与行业要素业务实现（含 PostGIS 机巢覆盖裁剪）
 *
 * @author mulan
 * @since 5.0.0
 */
@Service
@RequiredArgsConstructor
public class LandmarkServiceImpl
    extends
    BaseServiceImpl<LandmarkMapper, LandmarkDO, LandmarkResp, LandmarkResp, LandmarkQuery, LandmarkReq>
    implements LandmarkService {

    @Override
    public void beforeCreate(LandmarkReq req) {
        this.normalizeAndValidate(req, null);
    }

    @Override
    public void afterCreate(LandmarkReq req, LandmarkDO entity) {
        if (StrUtil.isNotBlank(req.getGeomGeoJson())) {
            baseMapper.updateGeometry(entity.getId(), req.getGeomGeoJson());
        }
    }

    @Override
    public void beforeUpdate(LandmarkReq req, Long id) {
        this.normalizeAndValidate(req, id);
    }

    @Override
    public void afterUpdate(LandmarkReq req, LandmarkDO entity) {
        if (StrUtil.isNotBlank(req.getGeomGeoJson())) {
            baseMapper.updateGeometry(entity.getId(), req.getGeomGeoJson());
        }
    }

    @Override
    public LandmarkResp get(Long id) {
        LandmarkResp resp = super.get(id);
        if (resp != null) {
            resp.setGeomGeoJson(baseMapper.selectGeomGeoJsonById(id));
        }
        return resp;
    }

    @Override
    public LandmarkCoverageClipResp clipByDockCoverage(Long landmarkId, Long dockId) {
        if (landmarkId == null) {
            throw new BusinessException("空间要素 ID 不能为空");
        }
        if (dockId == null) {
            throw new BusinessException("机巢 ID 不能为空");
        }
        String clipped = baseMapper.clipByDockCoverage(landmarkId, dockId);
        return new LandmarkCoverageClipResp(landmarkId, dockId, StrUtil.isNotBlank(clipped),
            clipped);
    }

    private void normalizeAndValidate(LandmarkReq req, Long id) {
        CheckUtils.throwIf(baseMapper.lambdaQuery()
            .eq(LandmarkDO::getLandmarkCode, req.getLandmarkCode())
            .ne(id != null, LandmarkDO::getId, id)
            .exists(), "编码为 [{}] 的空间要素已存在", req.getLandmarkCode());
        if (req.getStatus() == null) {
            req.setStatus(1);
        }
        if (StrUtil.isBlank(req.getPropertiesJson())) {
            req.setPropertiesJson("{}");
        }
    }
}
