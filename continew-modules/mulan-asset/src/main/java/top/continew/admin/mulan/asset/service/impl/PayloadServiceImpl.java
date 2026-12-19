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
import top.continew.admin.mulan.asset.mapper.PayloadMapper;
import top.continew.admin.mulan.asset.model.entity.PayloadDO;
import top.continew.admin.mulan.asset.model.query.PayloadQuery;
import top.continew.admin.mulan.asset.model.req.PayloadReq;
import top.continew.admin.mulan.asset.model.resp.PayloadResp;
import top.continew.admin.mulan.asset.service.PayloadService;
import top.continew.starter.core.util.validation.CheckUtils;

/**
 * 挂载载荷台账业务实现
 *
 * @author mulan
 * @since 5.0.0
 */
@Service
@RequiredArgsConstructor
public class PayloadServiceImpl
    extends
    BaseServiceImpl<PayloadMapper, PayloadDO, PayloadResp, PayloadResp, PayloadQuery, PayloadReq>
    implements PayloadService {

    @Override
    public void beforeCreate(PayloadReq req) {
        this.normalizeAndValidate(req, null);
    }

    @Override
    public void beforeUpdate(PayloadReq req, Long id) {
        this.normalizeAndValidate(req, id);
    }

    private void normalizeAndValidate(PayloadReq req, Long id) {
        CheckUtils.throwIf(baseMapper.lambdaQuery()
            .eq(PayloadDO::getPayloadSn, req.getPayloadSn())
            .ne(id != null, PayloadDO::getId, id)
            .exists(), "序列号为 [{}] 的挂载载荷已存在", req.getPayloadSn());
        if (req.getStatus() == null) {
            req.setStatus(1);
        }
        if (StrUtil.isBlank(req.getSpecJson())) {
            req.setSpecJson("{}");
        }
    }
}
