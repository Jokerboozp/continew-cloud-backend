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

package top.continew.cloud.biz.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;

/**
 * 业务示例创建/更新请求参数
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Data
@Schema(description = "业务示例请求参数")
public class BizDemoReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 业务编码
     */
    @Schema(description = "业务编码", example = "BIZ_001")
    @NotBlank(message = "业务编码不能为空")
    @Length(max = 64, message = "业务编码长度不能超过 {max} 个字符")
    private String code;

    /**
     * 业务名称
     */
    @Schema(description = "业务名称", example = "示例业务单")
    @NotBlank(message = "业务名称不能为空")
    @Length(max = 128, message = "业务名称长度不能超过 {max} 个字符")
    private String name;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @Length(max = 500, message = "备注长度不能超过 {max} 个字符")
    private String remark;
}
