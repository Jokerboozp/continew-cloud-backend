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

package top.continew.admin.mulan.airspace.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;

/**
 * 空域审批审核操作请求参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "空域审批审核操作请求参数")
public class AirspaceReviewReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "审核人用户 ID（可选，未传时由服务端取当前登录用户）")
    private Long reviewerId;

    @Schema(description = "审核意见或驳回原因")
    @Length(max = 500, message = "审核意见长度不能超过 {max} 个字符")
    private String comment;
}
