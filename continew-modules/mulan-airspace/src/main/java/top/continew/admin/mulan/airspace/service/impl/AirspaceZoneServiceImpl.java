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

package top.continew.admin.mulan.airspace.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.continew.admin.mulan.airspace.mapper.AirspaceZoneMapper;
import top.continew.admin.mulan.airspace.model.entity.AirspaceZoneDO;
import top.continew.admin.mulan.airspace.service.AirspaceZoneService;
import top.continew.starter.data.service.impl.ServiceImpl;

/**
 * 空域与电子围栏业务实现（骨架）
 *
 * @author mulan
 * @since 4.2.0
 */
@Service
@RequiredArgsConstructor
public class AirspaceZoneServiceImpl
    extends ServiceImpl<AirspaceZoneMapper, AirspaceZoneDO>
    implements AirspaceZoneService {
}
