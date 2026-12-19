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

package top.continew.admin.mulan.airspace.model.entity;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 高频飞控遥测轨迹点（对应 PostgreSQL 按月范围分区表 mulan_flight_telemetry）
 *
 * @author mulan
 * @since 5.0.0
 */
@Data
public class FlightTelemetryDO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long tenantId;
    private Long deptId;
    private Long droneId;
    private String droneCode;
    private Long orderId;
    private Long sortieId;
    private String dataSource;
    private Boolean isPrimary;
    private Long sourceSessionId;
    private Integer seqNo;
    private Long sampleTimeMs;
    private Double longitude;
    private Double latitude;
    private Double altitudeAslM;
    private Double altitudeEllipM;
    private Double altitudeRelM;
    private Double speedHorizontalM;
    private Double speedVerticalM;
    private Double azimuthDeg;
    private Double pitchDeg;
    private Double rollDeg;
    private Double batteryPct;
    private Boolean isFlying;
    private LocalDateTime createTime;
}
