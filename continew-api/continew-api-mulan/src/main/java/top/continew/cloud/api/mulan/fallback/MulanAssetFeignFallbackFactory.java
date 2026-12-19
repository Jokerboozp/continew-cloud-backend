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

package top.continew.cloud.api.mulan.fallback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import top.continew.cloud.api.mulan.feign.MulanAssetFeignClient;
import top.continew.cloud.common.core.model.CloudResult;

/**
 * 木兰资源台账 Feign 降级工厂
 *
 * @author ContiNew Cloud
 * @since 1.0.0
 */
@Slf4j
@Component
public class MulanAssetFeignFallbackFactory implements FallbackFactory<MulanAssetFeignClient> {

    @Override
    public MulanAssetFeignClient create(Throwable cause) {
        log.error("调用 mulan-asset 内部接口触发熔断降级: {}", cause.getMessage(), cause);
        return droneCode -> CloudResult.fail("资源台账服务暂不可用，请稍后重试");
    }
}
