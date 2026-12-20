/*
 * Copyright (c) 2026 Jokerboozp
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 */

package top.continew.admin.controller.inner;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.same.SaSameUtil;
import cn.dev33.satoken.stp.StpUtil;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import top.continew.admin.common.context.UserContext;
import top.continew.admin.common.context.UserContextHolder;
import top.continew.cloud.api.system.dto.AiPrincipal;
import top.continew.cloud.common.core.model.CloudResult;

import java.util.Objects;

/**
 * 保留登录态、强退及租户校验，不对身份查询应用 SaIgnore。
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Hidden
@RestController
public class InnerAiAccessController {

    /**
     * 防止同一用户切换租户后复用另一租户的权限快照。
     * @return 可信身份
     */
    @SaCheckPermission("ai:chat:use")
    @GetMapping("/inner/ai/principal")
    public CloudResult<AiPrincipal> principal() {
        SaSameUtil.checkCurrentRequestToken();
        long user = StpUtil.getLoginIdAsLong();
        Long tenant = UserContextHolder.getExtraContext().getTenantId();
        UserContext context = UserContextHolder.getContext();
        if (context == null || !Objects.equals(context.getId(), user)
            || !Objects.equals(context.getTenantId(), tenant)) {
            return CloudResult.fail("403", "租户会话已变更，请重新登录");
        }
        return CloudResult.ok(new AiPrincipal(tenant == null ? 0L : tenant, user));
    }
}
