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

package top.continew.admin.mulan.asset.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;

/**
 * 空间地标与行业要素创建或修改请求参数
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
@Schema(description = "空间地标与行业要素创建或修改请求参数")
public class LandmarkReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "所属部门 ID")
    private Long deptId;

    @Schema(description = "要素编码", example = "RIVER-DH-001")
    @NotBlank(message = "要素编码不能为空")
    @Length(max = 64, message = "要素编码长度不能超过 {max} 个字符")
    private String landmarkCode;

    @Schema(description = "要素名称", example = "东湖主河道")
    @NotBlank(message = "要素名称不能为空")
    @Length(max = 128, message = "要素名称长度不能超过 {max} 个字符")
    private String landmarkName;

    @Schema(description = "要素分类（RIVER / FOREST_ZONE / POI / LANDING_PAD）", example = "RIVER")
    @NotBlank(message = "要素分类不能为空")
    @Length(max = 32, message = "要素分类长度不能超过 {max} 个字符")
    private String category;

    @Schema(description = "PostGIS 空间几何 GeoJSON")
    @NotBlank(message = "空间几何 GeoJSON 不能为空")
    private String geomGeoJson;

    @Schema(description = "要素扩展属性 JSON", example = "{}")
    private String propertiesJson;

    @Schema(description = "启用状态（1 启用 2 禁用）", example = "1")
    private Integer status;

    @Schema(description = "备注描述")
    @Length(max = 500, message = "备注长度不能超过 {max} 个字符")
    private String description;
}
