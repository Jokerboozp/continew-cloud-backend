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

package top.continew.admin.controller.inner;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.collection.CollUtil;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.continew.admin.system.enums.LogStatusEnum;
import top.continew.admin.system.mapper.LogMapper;
import top.continew.admin.system.model.entity.LogDO;
import top.continew.cloud.api.system.dto.RemoteLogRecordDTO;
import top.continew.cloud.common.core.model.CloudResult;
import top.continew.starter.extension.tenant.util.TenantUtils;

import java.util.List;

/**
 * 内部分布式操作日志批量入库接口
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Hidden
@SaIgnore
@RestController
@RequiredArgsConstructor
@RequestMapping("/inner/log")
public class InnerLogController {

    private final LogMapper logMapper;

    /**
     * 批量保存业务微服务上报的操作日志
     *
     * @param records 日志列表
     * @return 执行结果
     */
    @PostMapping("/batch")
    public CloudResult<Void> saveBatch(@RequestBody List<RemoteLogRecordDTO> records) {
        if (CollUtil.isEmpty(records)) {
            return CloudResult.ok(null);
        }
        for (RemoteLogRecordDTO record : records) {
            LogDO logDO = toLogDO(record);
            if (record.getTenantId() != null) {
                TenantUtils.execute(record.getTenantId(), () -> logMapper.insert(logDO));
            } else {
                logMapper.insert(logDO);
            }
        }
        return CloudResult.ok(null);
    }

    private LogDO toLogDO(RemoteLogRecordDTO record) {
        LogDO logDO = new LogDO();
        logDO.setTraceId(record.getTraceId());
        logDO.setDescription(record.getDescription());
        logDO.setModule(record.getModule());
        logDO.setRequestUrl(record.getRequestUrl());
        logDO.setRequestMethod(record.getRequestMethod());
        logDO.setRequestHeaders(record.getRequestHeaders());
        logDO.setRequestBody(record.getRequestBody());
        logDO.setStatusCode(record.getStatusCode());
        logDO.setResponseHeaders(record.getResponseHeaders());
        logDO.setResponseBody(record.getResponseBody());
        logDO.setTimeTaken(record.getTimeTaken());
        logDO.setIp(record.getIp());
        logDO.setAddress(record.getAddress());
        logDO.setBrowser(record.getBrowser());
        logDO.setOs(record.getOs());
        logDO.setStatus(Integer.valueOf(2).equals(record.getStatus()) ? LogStatusEnum.FAILURE
            : LogStatusEnum.SUCCESS);
        logDO.setErrorMsg(record.getErrorMsg());
        logDO.setCreateUser(record.getCreateUser());
        logDO.setCreateTime(record.getCreateTime());
        return logDO;
    }
}
