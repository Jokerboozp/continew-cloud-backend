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

package top.continew.admin.mulan.iot.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import top.continew.admin.common.base.model.entity.TenantBaseDO;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 遥控器设备动态鉴权凭证实体
 *
 * @author mulan
 * @since 4.2.0
 */
@Data
@TableName("mulan_rc_credential")
public class RcCredentialDO extends TenantBaseDO {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 所属部门 ID
     */
    private Long deptId;

    /**
     * 遥控器序列号
     */
    private String rcSn;

    /**
     * 默认绑定无人机 ID
     */
    private Long droneId;

    /**
     * 密钥哈希摘要（明文不落库）
     */
    private String deviceSecretHash;

    /**
     * 客户端版本
     */
    private String appVersion;

    /**
     * 最近活跃时间
     */
    private LocalDateTime lastActiveAt;

    /**
     * 状态（1 正常 2 吊销）
     */
    private Integer status;

    /**
     * 备注描述
     */
    private String description;
}
