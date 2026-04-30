package com.hrm.erp.modules.robotics.sensor;

import com.hrm.erp.modules.robotics.domain.GPSData;
import com.hrm.erp.modules.robotics.domain.Vector3D;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Random;

@Component
public class MockGPSSensor implements Sensor<GPSData> {
    private final String sensorId = "GPS-001";
    private final Random random = new Random();

    @Override
    public String getSensorId() {
        return sensorId;
    }

    @Override
    public GPSData getLatestData() {
        GPSData data = new GPSData();
        data.setSensorId(sensorId);
        data.setTimestamp(Instant.now());
        data.setLatitude(37.7749 + random.nextGaussian() * 0.0001);
        data.setLongitude(-122.4194 + random.nextGaussian() * 0.0001);
        data.setAltitude(10.0 + random.nextGaussian() * 0.5);
        data.setPosition(new Vector3D(random.nextGaussian() * 0.5, random.nextGaussian() * 0.5, random.nextGaussian() * 0.5));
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
