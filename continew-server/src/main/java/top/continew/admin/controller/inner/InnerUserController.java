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
import top.continew.admin.system.mapper.user.UserMapper;
import top.continew.admin.system.model.entity.user.UserDO;
import top.continew.cloud.common.core.model.CloudResult;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 内部用户批量查询接口（仅允许通过 Same-Token 内部调用，网关层禁止公网访问）
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Hidden
@SaIgnore
@RestController
@RequiredArgsConstructor
@RequestMapping("/inner/user")
public class InnerUserController {

    private final UserMapper userMapper;

    /**
     * 批量根据用户 ID 查询昵称映射
     *
     * @param ids 用户 ID 集合
     * @return 用户 ID -> 昵称映射
     */
    @PostMapping("/names")
    public CloudResult<Map<Long, String>> listNicknamesByIds(@RequestBody Set<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return CloudResult.ok(Collections.emptyMap());
        }
        List<UserDO> users = userMapper.selectBatchIds(ids);
        Map<Long, String> result = new HashMap<>(users.size());
        for (UserDO user : users) {
            if (user != null && user.getId() != null) {
                result.put(user.getId(), user.getNickname());
            }
        }
        return CloudResult.ok(result);
    }
}
