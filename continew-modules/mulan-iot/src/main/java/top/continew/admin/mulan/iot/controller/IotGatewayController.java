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

package top.continew.admin.mulan.iot.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.continew.admin.mulan.iot.config.MulanIotProperties;

import java.util.Map;

/**
 * EMQX 实时接入授权与大疆/ZLM 物联网回调 API（骨架）
 *
 * @author mulan
 * @since 4.2.0
 */
@Tag(name = "木兰物联接入 - 实时总线与回调 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/mulan/iot")
public class IotGatewayController {

    private final MulanIotProperties mulanIotProperties;

    /**
     * 签发前端短期 EMQX 连接凭证（骨架占位）
     *
     * @return EMQX 接入基础信息
     */
    @Operation(summary = "获取实时总线接入配置", description = "骨架接口：后续接入 10 分钟短期凭证签发与部门级 Topic ACL")
    @SaCheckPermission("mulan:iot:realtime:grant")
    @GetMapping("/realtime/grant")
    public Map<String, Object> issueRealtimeGrant() {
        return Map.of("enabled", mulanIotProperties.getEmqx().isEnabled(), "wsUrl",
            mulanIotProperties.getEmqx().getWsUrl() != null
                ? mulanIotProperties.getEmqx().getWsUrl()
                : "/mqtt");
    }

    /**
     * EMQX HTTP AuthN 回调（骨架占位，默认 fail-closed 拒绝）
     *
     * @param payload EMQX 认证请求体
     * @return 认证结果
     */
    @Operation(summary = "EMQX 认证回调", description = "骨架接口：后续校验服务账号、短期 Web 凭证与遥控器设备密钥")
    @SaIgnore
    @PostMapping("/emqx/authn")
    public Map<String, Object> emqxAuthn(@RequestBody Map<String, Object> payload) {
        return Map.of("result", "deny");
    }

    /**
     * EMQX HTTP AuthZ 回调（骨架占位，默认 fail-closed 拒绝）
     *
     * @param payload EMQX 鉴权请求体
     * @return 鉴权结果
     */
    @Operation(summary = "EMQX 鉴权回调", description = "骨架接口：后续按部门树与设备归属实施严格 Topic ACL")
    @SaIgnore
    @PostMapping("/emqx/authz")
    public Map<String, Object> emqxAuthz(@RequestBody Map<String, Object> payload) {
        return Map.of("result", "deny");
    }
}
