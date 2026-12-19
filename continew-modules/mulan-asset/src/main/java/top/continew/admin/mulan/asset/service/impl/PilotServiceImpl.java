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
import top.continew.admin.mulan.asset.mapper.PilotMapper;
import top.continew.admin.mulan.asset.model.entity.PilotDO;
import top.continew.admin.mulan.asset.model.query.PilotQuery;
import top.continew.admin.mulan.asset.model.req.PilotReq;
import top.continew.admin.mulan.asset.model.resp.PilotResp;
import top.continew.admin.mulan.asset.service.PilotService;
import top.continew.starter.core.util.validation.CheckUtils;

/**
 * 飞手台账业务实现
 *
 * @author mulan
 * @since 5.0.0
 */
@Service
@RequiredArgsConstructor
public class PilotServiceImpl
    extends BaseServiceImpl<PilotMapper, PilotDO, PilotResp, PilotResp, PilotQuery, PilotReq>
    implements PilotService {

    @Override
    public void beforeCreate(PilotReq req) {
        this.normalizeAndValidate(req, null);
    }

    @Override
    public void beforeUpdate(PilotReq req, Long id) {
        this.normalizeAndValidate(req, id);
    }

    private void normalizeAndValidate(PilotReq req, Long id) {
        if (StrUtil.isNotBlank(req.getLicenseNo())) {
            CheckUtils.throwIf(baseMapper.lambdaQuery()
                .eq(PilotDO::getLicenseNo, req.getLicenseNo())
                .ne(id != null, PilotDO::getId, id)
                .exists(), "执照编号为 [{}] 的飞手已存在", req.getLicenseNo());
        }
        if (req.getStatus() == null) {
            req.setStatus(1);
        }
    }
}
