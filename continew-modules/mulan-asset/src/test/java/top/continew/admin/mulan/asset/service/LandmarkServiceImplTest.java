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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import top.continew.admin.mulan.asset.mapper.LandmarkMapper;
import top.continew.admin.mulan.asset.model.resp.LandmarkCoverageClipResp;
import top.continew.admin.mulan.asset.service.impl.LandmarkServiceImpl;
import top.continew.starter.core.exception.BusinessException;

/**
 * 空间地标与行业要素服务单元测试
 *
 * @author mulan
 * @since 5.0.0
 */
@ExtendWith(MockitoExtension.class)
class LandmarkServiceImplTest {

    @Mock
    private LandmarkMapper landmarkMapper;

    private LandmarkServiceImpl landmarkService;

    @BeforeEach
    void setUp() {
        landmarkService = new LandmarkServiceImpl();
        ReflectionTestUtils.setField(landmarkService, "baseMapper", landmarkMapper);
    }

    @Test
    void shouldReturnCoveredClipResultWhenIntersecting() {
        String geoJson =
            "{\"type\":\"Polygon\",\"coordinates\":[[[114.3,30.5],[114.31,30.5],[114.31,30.51],[114.3,30.5]]]}";
        when(landmarkMapper.clipByDockCoverage(10L, 20L)).thenReturn(geoJson);

        LandmarkCoverageClipResp resp = landmarkService.clipByDockCoverage(10L, 20L);
        assertTrue(resp.getCovered());
        assertEquals(geoJson, resp.getClippedGeoJson());
    }

    @Test
    void shouldReturnNotCoveredWhenNoIntersection() {
        when(landmarkMapper.clipByDockCoverage(10L, 21L)).thenReturn(null);

        LandmarkCoverageClipResp resp = landmarkService.clipByDockCoverage(10L, 21L);
        assertFalse(resp.getCovered());
        assertNull(resp.getClippedGeoJson());
    }

    @Test
    void shouldValidateIdsOnClipQuery() {
        assertThrows(BusinessException.class,
            () -> landmarkService.clipByDockCoverage(null, 20L));
        assertThrows(BusinessException.class,
            () -> landmarkService.clipByDockCoverage(10L, null));
    }
}
