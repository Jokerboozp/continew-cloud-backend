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

package top.continew.admin.mulan.asset.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import top.continew.admin.mulan.asset.mapper.DockMapper;
import top.continew.admin.mulan.asset.model.entity.DockDO;
import top.continew.admin.mulan.asset.model.req.DockReq;
import top.continew.admin.mulan.asset.model.resp.DockCoverageResp;
import top.continew.admin.mulan.asset.service.impl.DockServiceImpl;
import top.continew.starter.core.exception.BusinessException;

import java.util.List;

/**
 * 机巢台账服务单元测试
 *
 * @author mulan
 * @since 5.0.0
 */
@ExtendWith(MockitoExtension.class)
class DockServiceImplTest {

    @Mock
    private DockMapper dockMapper;

    private DockServiceImpl dockService;

    @BeforeEach
    void setUp() {
        dockService = new DockServiceImpl();
        ReflectionTestUtils.setField(dockService, "baseMapper", dockMapper);
    }

    @Test
    void shouldRejectInvalidCoordinatesOnCoveringQuery() {
        assertThrows(BusinessException.class,
            () -> dockService.listCoveringDocks(null, 30.59, null));
        assertThrows(BusinessException.class,
            () -> dockService.listCoveringDocks(181.0, 30.59, null));
        assertThrows(BusinessException.class,
            () -> dockService.listCoveringDocks(114.30, -91.0, null));
    }

    @Test
    void shouldDelegateCoveringQueryToPostGisMapper() {
        DockCoverageResp item = new DockCoverageResp();
        item.setId(1001L);
        item.setDockSn("PFDOCK20000001");
        item.setDistanceM(1280.5);
        when(dockMapper.selectCoveringDocks(114.3055, 30.5928, "FIXED"))
            .thenReturn(List.of(item));

        List<DockCoverageResp> result = dockService.listCoveringDocks(114.3055, 30.5928, "FIXED");
        assertEquals(1, result.size());
        assertEquals("PFDOCK20000001", result.get(0).getDockSn());
        verify(dockMapper).selectCoveringDocks(114.3055, 30.5928, "FIXED");
    }

    @Test
    void shouldSyncPostGisPointOnlyWhenCoordinatesPresent() {
        DockDO entity = new DockDO();
        entity.setId(2001L);

        DockReq withCoords = new DockReq();
        withCoords.setLongitude(114.3055);
        withCoords.setLatitude(30.5928);
        dockService.afterCreate(withCoords, entity);
        verify(dockMapper).updateLocationPoint(2001L, 114.3055, 30.5928);

        DockReq withoutCoords = new DockReq();
        dockService.afterUpdate(withoutCoords, entity);
        verify(dockMapper, never()).updateLocationPoint(2001L, null, null);
    }
}
