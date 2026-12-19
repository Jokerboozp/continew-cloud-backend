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
import top.continew.admin.mulan.asset.mapper.DroneMapper;
import top.continew.admin.mulan.asset.model.entity.DroneDO;
import top.continew.admin.mulan.asset.model.query.DroneQuery;
import top.continew.admin.mulan.asset.model.req.DroneReq;
import top.continew.admin.mulan.asset.model.resp.DroneResp;
import top.continew.admin.mulan.asset.service.DroneService;
import top.continew.starter.core.util.validation.CheckUtils;

/**
 * 无人机台账业务实现
 *
 * @author mulan
 * @since 5.0.0
 */
@Service
@RequiredArgsConstructor
public class DroneServiceImpl
    extends BaseServiceImpl<DroneMapper, DroneDO, DroneResp, DroneResp, DroneQuery, DroneReq>
    implements DroneService {

    @Override
    public void beforeCreate(DroneReq req) {
        this.normalizeAndValidate(req, null);
    }

    @Override
    public void beforeUpdate(DroneReq req, Long id) {
        this.normalizeAndValidate(req, id);
    }

    private void normalizeAndValidate(DroneReq req, Long id) {
        CheckUtils.throwIf(baseMapper.lambdaQuery()
            .eq(DroneDO::getDroneSn, req.getDroneSn())
            .ne(id != null, DroneDO::getId, id)
            .exists(), "序列号为 [{}] 的无人机已存在", req.getDroneSn());
        CheckUtils.throwIf(baseMapper.lambdaQuery()
            .eq(DroneDO::getDroneCode, req.getDroneCode())
            .ne(id != null, DroneDO::getId, id)
            .exists(), "编号为 [{}] 的无人机已存在", req.getDroneCode());
        if (req.getStatus() == null) {
            req.setStatus(1);
        }
        if (StrUtil.isBlank(req.getExtJson())) {
            req.setExtJson("{}");
        }
    }
}
