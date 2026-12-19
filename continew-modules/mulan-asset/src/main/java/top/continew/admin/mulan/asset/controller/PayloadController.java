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

package top.continew.admin.mulan.asset.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RestController;
import top.continew.admin.common.base.controller.BaseController;
import top.continew.admin.mulan.asset.model.query.PayloadQuery;
import top.continew.admin.mulan.asset.model.req.PayloadReq;
import top.continew.admin.mulan.asset.model.resp.PayloadResp;
import top.continew.admin.mulan.asset.service.PayloadService;
import top.continew.starter.extension.crud.annotation.CrudRequestMapping;
import top.continew.starter.extension.crud.enums.Api;

/**
 * 挂载载荷台账管理 API
 *
 * @author mulan
 * @since 5.0.0
 */
@Tag(name = "木兰资源台账 - 挂载载荷 API")
@RestController
@CrudRequestMapping(value = "/mulan/asset/payload",
    api = {Api.PAGE, Api.LIST, Api.GET, Api.CREATE, Api.UPDATE, Api.BATCH_DELETE})
public class PayloadController
    extends BaseController<PayloadService, PayloadResp, PayloadResp, PayloadQuery, PayloadReq> {
}
