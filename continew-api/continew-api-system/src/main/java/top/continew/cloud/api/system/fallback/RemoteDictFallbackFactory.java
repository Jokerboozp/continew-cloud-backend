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

package top.continew.cloud.api.system.fallback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import top.continew.cloud.api.system.feign.RemoteDictApi;
import top.continew.cloud.common.core.model.CloudResult;

import java.util.Collections;

/**
 * 系统字典远程接口降级工厂
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Slf4j
@Component
public class RemoteDictFallbackFactory implements FallbackFactory<RemoteDictApi> {

    @Override
    public RemoteDictApi create(Throwable cause) {
        log.error("调用 continew-system 字典服务失败，触发降级：{}", cause.getMessage());
        return code -> CloudResult.ok(Collections.emptyList());
    }
}
