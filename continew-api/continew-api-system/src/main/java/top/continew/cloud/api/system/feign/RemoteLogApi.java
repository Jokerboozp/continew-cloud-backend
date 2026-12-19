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

package top.continew.cloud.api.system.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import top.continew.cloud.api.system.dto.RemoteLogRecordDTO;
import top.continew.cloud.api.system.fallback.RemoteLogFallbackFactory;
import top.continew.cloud.common.core.constant.CloudServiceConstants;
import top.continew.cloud.common.core.model.CloudResult;

import java.util.List;

/**
 * 系统操作日志远程批量上报 Feign 接口
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@FeignClient(contextId = "remoteLogApi", value = CloudServiceConstants.SYSTEM_SERVICE,
    fallbackFactory = RemoteLogFallbackFactory.class)
public interface RemoteLogApi {

    /**
     * 批量保存分布式业务微服务产生的操作日志
     *
     * @param records 操作日志列表
     * @return 执行结果
     */
    @PostMapping("/inner/log/batch")
    CloudResult<Void> saveBatch(@RequestBody List<RemoteLogRecordDTO> records);
}
