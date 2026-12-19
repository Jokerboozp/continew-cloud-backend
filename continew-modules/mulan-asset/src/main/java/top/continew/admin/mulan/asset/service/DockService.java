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
import top.continew.admin.mulan.asset.model.entity.DockDO;
import top.continew.admin.mulan.asset.model.query.DockQuery;
import top.continew.admin.mulan.asset.model.req.DockReq;
import top.continew.admin.mulan.asset.model.resp.DockCoverageResp;
import top.continew.admin.mulan.asset.model.resp.DockResp;
import top.continew.starter.data.service.IService;

import java.util.List;

/**
 * 机巢台账业务接口
 *
 * @author mulan
 * @since 5.0.0
 */
public interface DockService
    extends BaseService<DockResp, DockResp, DockQuery, DockReq>, IService<DockDO> {

    /**
     * PostGIS 空间查询：查找服务半径覆盖目标坐标点的启用机巢列表
     *
     * @param longitude 目标经度（WGS84）
     * @param latitude  目标纬度（WGS84）
     * @param dockType  可选机巢类型（FIXED / MOBILE）
     * @return 覆盖机巢列表（按距离由近到远排序）
     */
    List<DockCoverageResp> listCoveringDocks(Double longitude, Double latitude, String dockType);
}
