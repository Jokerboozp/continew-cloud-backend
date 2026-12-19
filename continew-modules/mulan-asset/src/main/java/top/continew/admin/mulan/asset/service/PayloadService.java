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
import top.continew.admin.mulan.asset.model.entity.PayloadDO;
import top.continew.admin.mulan.asset.model.query.PayloadQuery;
import top.continew.admin.mulan.asset.model.req.PayloadReq;
import top.continew.admin.mulan.asset.model.resp.PayloadResp;
import top.continew.starter.data.service.IService;

/**
 * 挂载载荷台账业务接口
 *
 * @author mulan
 * @since 5.0.0
 */
public interface PayloadService
    extends BaseService<PayloadResp, PayloadResp, PayloadQuery, PayloadReq>, IService<PayloadDO> {
}
