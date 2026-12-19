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

package top.continew.cloud.api.mulan.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import top.continew.cloud.api.mulan.dto.DroneBasicDTO;
import top.continew.cloud.api.mulan.fallback.MulanAssetFeignFallbackFactory;
import top.continew.cloud.common.core.constant.CloudServiceConstants;
import top.continew.cloud.common.core.model.CloudResult;

/**
 * 木兰资源台账内部 Feign 契约（供 mulan-task / mulan-airspace / mulan-iot 查询设备台账）
 *
 * @author ContiNew Cloud
 * @since 1.0.0
 */
@FeignClient(
    contextId = "mulanAssetFeignClient",
    value = CloudServiceConstants.MULAN_ASSET,
    path = "/inner/mulan/asset",
    fallbackFactory = MulanAssetFeignFallbackFactory.class)
public interface MulanAssetFeignClient {

    /**
     * 按无人机编码查询基础台账信息
     *
     * @param droneCode 无人机编码
     * @return 无人机基础信息
     */
    @GetMapping("/drone/{droneCode}")
    CloudResult<DroneBasicDTO> getDroneByCode(@PathVariable("droneCode") String droneCode);
}
