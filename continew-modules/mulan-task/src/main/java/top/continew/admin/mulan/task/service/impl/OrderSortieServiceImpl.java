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

package top.continew.admin.mulan.task.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.continew.admin.mulan.task.mapper.OrderSortieMapper;
import top.continew.admin.mulan.task.model.entity.OrderSortieDO;
import top.continew.admin.mulan.task.service.OrderSortieService;
import top.continew.starter.data.service.impl.ServiceImpl;

/**
 * 飞行架次台账业务实现（骨架）
 *
 * @author mulan
 * @since 4.2.0
 */
@Service
@RequiredArgsConstructor
public class OrderSortieServiceImpl
    extends ServiceImpl<OrderSortieMapper, OrderSortieDO>
    implements OrderSortieService {
}
