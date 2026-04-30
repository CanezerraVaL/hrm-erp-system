package com.hrm.erp.modules.robotics.fusion;

import com.hrm.erp.modules.robotics.domain.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimpleKalmanFilterTest {

    @Test
    void testFusion() {
        SimpleKalmanFilter filter = new SimpleKalmanFilter();
        
        GPSData gpsData = new GPSData();
        gpsData.setPosition(new Vector3D(10, 10, 0));
        gpsData.setTimestamp(Instant.now());
        
        IMUData imuData = new IMUData();
        imuData.setLinearAcceleration(new Vector3D(1, 0, 0));
        imuData.setOrientation(Quaternion.identity());
        imuData.setTimestamp(Instant.now());
        
        FusedState state = filter.fuse(List.of(gpsData, imuData), null);
        
        assertNotNull(state);
        assertNotNull(state.getPosition());
        // GPS weight is 0.7, so position should be biased towards 10,10,0
        assertTrue(state.getPosition().getX() > 5);
        assertEquals(0.85, state.getConfidence());
    }
}
