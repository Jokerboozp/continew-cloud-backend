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
import top.continew.cloud.api.system.fallback.RemoteUserFallbackFactory;
import top.continew.cloud.common.core.constant.CloudServiceConstants;
import top.continew.cloud.common.core.model.CloudResult;

import java.util.Map;
import java.util.Set;

/**
 * 系统用户远程 Feign 接口
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@FeignClient(contextId = "remoteUserApi", value = CloudServiceConstants.SYSTEM_SERVICE,
    fallbackFactory = RemoteUserFallbackFactory.class)
public interface RemoteUserApi {

    /**
     * 批量查询用户昵称（用于 Crane4j 跨服务免 N+1 填充）
     *
     * @param ids 用户 ID 集合
     * @return 用户 ID -> 昵称映射
     */
    @PostMapping("/inner/user/names")
    CloudResult<Map<Long, String>> listNicknamesByIds(@RequestBody Set<Long> ids);
}
