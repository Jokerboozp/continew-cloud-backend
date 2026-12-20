/*
 * Copyright (c) 2026 Jokerboozp
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 */

package top.continew.cloud.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * 额度按上海自然日计算。模型调用期限短于数据库预留的有效期。
 *
 * @param model 模型名称
 * @param userDaily 个人日额度
 * @param tenantDaily 租户日额度
 * @param userConcurrency 个人并发上限
 * @param tenantConcurrency 租户并发上限
 * @param historyTurns 历史轮数
 * @param maxOutput 输出上限
 * @param timeoutSeconds 调用秒数上限
 * @author Jokerboozp
 * @since 1.0.0
 */
@Validated
@ConfigurationProperties("continew.ai")
record AiLimits(@NotBlank String model, @Min(1) long userDaily, @Min(1) long tenantDaily,
    @Min(1) int userConcurrency, @Min(1) int tenantConcurrency,
    @Min(1) @Max(20) int historyTurns, @Min(1) @Max(32768) int maxOutput,
    @Min(1) @Max(120) int timeoutSeconds) {
}
