/*
 * Copyright (c) 2026 Jokerboozp
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 */

package top.continew.cloud.api.system.dto;

/**
 * 由系统服务核验的 AI 用户归属。
 *
 * @param tenantId 租户编号
 * @param userId 用户编号
 * @author Jokerboozp
 * @since 1.0.0
 */
public record AiPrincipal(long tenantId, long userId) {
}
