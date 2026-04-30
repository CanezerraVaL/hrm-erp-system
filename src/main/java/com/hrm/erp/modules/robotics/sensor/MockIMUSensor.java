package com.hrm.erp.modules.robotics.sensor;

import com.hrm.erp.modules.robotics.domain.IMUData;
import com.hrm.erp.modules.robotics.domain.Quaternion;
import com.hrm.erp.modules.robotics.domain.Vector3D;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Random;

@Component
public class MockIMUSensor implements Sensor<IMUData> {
    private final String sensorId = "IMU-001";
    private final Random random = new Random();

    @Override
    public String getSensorId() {
        return sensorId;
    }

    @Override
    public IMUData getLatestData() {
        IMUData data = new IMUData();
        data.setSensorId(sensorId);
        data.setTimestamp(Instant.now());
        data.setLinearAcceleration(new Vector3D(random.nextGaussian() * 0.1, random.nextGaussian() * 0.1, 9.81 + random.nextGaussian() * 0.1));
        data.setAngularVelocity(new Vector3D(random.nextGaussian() * 0.01, random.nextGaussian() * 0.01, random.nextGaussian() * 0.01));
        data.setOrientation(Quaternion.identity());
        return data;
    }

    @Override
    public void start() {
        // Mock start
    }

    @Override
    public void stop() {
        // Mock stop
    }
}
