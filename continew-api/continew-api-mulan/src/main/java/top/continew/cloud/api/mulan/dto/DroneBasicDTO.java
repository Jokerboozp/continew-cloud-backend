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

package top.continew.cloud.api.mulan.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 无人机基础台账跨服务 DTO
 *
 * @author ContiNew Cloud
 * @since 1.0.0
 */
@Data
public class DroneBasicDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String droneSn;
    private String droneCode;
    private String droneName;
    private Long dockId;
    private Long deptId;
    private Integer onlineStatus;
    private Integer status;
}
