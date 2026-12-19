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
import top.continew.admin.mulan.asset.model.entity.LandmarkDO;
import top.continew.admin.mulan.asset.model.query.LandmarkQuery;
import top.continew.admin.mulan.asset.model.req.LandmarkReq;
import top.continew.admin.mulan.asset.model.resp.LandmarkCoverageClipResp;
import top.continew.admin.mulan.asset.model.resp.LandmarkResp;
import top.continew.starter.data.service.IService;

/**
 * 空间地标与行业要素业务接口
 *
 * @author mulan
 * @since 5.0.0
 */
public interface LandmarkService
    extends BaseService<LandmarkResp, LandmarkResp, LandmarkQuery, LandmarkReq>,
    IService<LandmarkDO> {

    /**
     * PostGIS 空间裁剪：计算指定机巢服务覆盖圆与地标/河道/林区的相交覆盖区域
     *
     * @param landmarkId 空间要素 ID
     * @param dockId     机巢 ID
     * @return 裁剪结果（含 GeoJSON）
     */
    LandmarkCoverageClipResp clipByDockCoverage(Long landmarkId, Long dockId);
}
