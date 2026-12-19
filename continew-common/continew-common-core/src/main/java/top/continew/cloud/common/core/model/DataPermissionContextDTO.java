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

package top.continew.cloud.common.core.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.Set;

/**
 * 跨服务共享的数据权限用户上下文（存入 Sa-Token Redis Session，实现零 RPC 数据权限拦截）
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Data
public class DataPermissionContextDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 所属部门 ID
     */
    private Long deptId;

    /**
     * 是否超级管理员
     */
    private boolean superAdmin;

    /**
     * 是否租户管理员
     */
    private boolean tenantAdmin;

    /**
     * 角色数据权限列表
     */
    private Set<RoleScope> roles = Collections.emptySet();

    /**
     * 角色编码集合（供下游微服务 @SaCheckRole 零 RPC 校验）
     */
    private Set<String> roleCodes = Collections.emptySet();

    /**
     * 权限码集合（供下游微服务 @SaCheckPermission 零 RPC 校验）
     */
    private Set<String> permissions = Collections.emptySet();

    /**
     * 角色数据范围项
     *
     * @author Jokerboozp
     * @since 1.0.0
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoleScope implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 角色 ID
         */
        private Long roleId;

        /**
         * 数据范围枚举名（ALL / DEPT_AND_CHILD / DEPT / SELF / CUSTOM）
         */
        private String dataScope;

        /**
         * 可见部门 ID 集合
         */
        private Set<Long> visibleDeptIds = Collections.emptySet();
    }
}
