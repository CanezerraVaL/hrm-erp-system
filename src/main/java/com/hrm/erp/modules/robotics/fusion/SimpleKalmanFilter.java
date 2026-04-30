package com.hrm.erp.modules.robotics.fusion;

import com.hrm.erp.modules.robotics.domain.*;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class SimpleKalmanFilter implements FusionAlgorithm {

    private static final double GPS_WEIGHT = 0.7;
    private static final double IMU_WEIGHT = 0.3;

    @Override
    public FusedState fuse(List<SensorData> sensorDataList, FusedState previousState) {
        Vector3D fusedPosition = (previousState != null) ? previousState.getPosition() : new Vector3D(0, 0, 0);
        Vector3D fusedVelocity = (previousState != null) ? previousState.getVelocity() : new Vector3D(0, 0, 0);
        Quaternion fusedOrientation = (previousState != null) ? previousState.getOrientation() : Quaternion.identity();

        for (SensorData data : sensorDataList) {
            if (data instanceof GPSData gpsData) {
                // Simple weighted average for position from GPS
                fusedPosition = new Vector3D(
                    fusedPosition.getX() * (1 - GPS_WEIGHT) + gpsData.getPosition().getX() * GPS_WEIGHT,
                    fusedPosition.getY() * (1 - GPS_WEIGHT) + gpsData.getPosition().getY() * GPS_WEIGHT,
                    fusedPosition.getZ() * (1 - GPS_WEIGHT) + gpsData.getPosition().getZ() * GPS_WEIGHT
                );
            } else if (data instanceof IMUData imuData) {
                // Integrate IMU acceleration for velocity and position (very simplified)
                // In a real KF, this would involve time steps (dt)
                fusedVelocity = fusedVelocity.add(imuData.getLinearAcceleration().multiply(0.01)); // assume 10ms dt
                fusedPosition = fusedPosition.add(fusedVelocity.multiply(0.01));
                fusedOrientation = imuData.getOrientation();
            }
        }

        return FusedState.builder()
                .position(fusedPosition)
                .velocity(fusedVelocity)
                .orientation(fusedOrientation)
                .timestamp(Instant.now())
                .confidence(0.85) // Static confidence for demo
                .build();
    }
}
