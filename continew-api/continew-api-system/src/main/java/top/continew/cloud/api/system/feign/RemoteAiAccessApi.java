/*
 * Copyright (c) 2026 Jokerboozp
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 */

package top.continew.cloud.api.system.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import top.continew.cloud.api.system.dto.AiPrincipal;
import top.continew.cloud.common.core.constant.CloudServiceConstants;
import top.continew.cloud.common.core.model.CloudResult;

/**
 * AI 服务只转交网关给出的凭证，由系统服务验证当前登录会话。
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@FeignClient(contextId = "remoteAiAccess", value = CloudServiceConstants.SYSTEM_SERVICE)
public interface RemoteAiAccessApi {

    /**
     * 获取有权使用对话的用户与租户。
     * @param authorization 登录凭证
     * @param sameToken 内部凭证
     * @param tenant 租户请求头
     * @param trace 跟踪编号
     * @return 核验后的身份
     */
    @GetMapping("/inner/ai/principal")
    CloudResult<AiPrincipal> authorize(@RequestHeader("Authorization") String authorization,
        @RequestHeader("SA-SAME-TOKEN") String sameToken,
        @RequestHeader("X-Tenant-Id") String tenant,
        @RequestHeader("X-Trace-Id") String trace);
}
