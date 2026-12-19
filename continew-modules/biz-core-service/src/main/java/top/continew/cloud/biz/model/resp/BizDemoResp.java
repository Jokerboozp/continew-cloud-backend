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

package top.continew.cloud.biz.model.resp;

import cn.crane4j.annotation.Assemble;
import cn.crane4j.annotation.Mapping;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import top.continew.cloud.common.core.constant.CloudServiceConstants;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 业务示例响应（演示 Crane4j 跨服务免 N+1 批量用户姓名填充）
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Data
@Schema(description = "业务示例响应")
public class BizDemoResp implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
     */
    @Schema(description = "主键 ID")
    private Long id;

    /**
     * 业务编码
     */
    @Schema(description = "业务编码")
    private String code;

    /**
     * 业务名称
     */
    @Schema(description = "业务名称")
    private String name;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private String status;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 创建人 ID（通过 Caffeine + 批量 Feign 自动填充 createUserName）
     */
    @Schema(description = "创建人 ID")
    @Assemble(container = CloudServiceConstants.CONTAINER_REMOTE_USER_NAME,
        props = @Mapping(ref = "createUserName"))
    private Long createUser;

    /**
     * 创建人昵称（Crane4j 自动填充）
     */
    @Schema(description = "创建人昵称")
    private String createUserName;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
