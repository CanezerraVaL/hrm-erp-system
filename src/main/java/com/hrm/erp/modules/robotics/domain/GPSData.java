package com.hrm.erp.modules.robotics.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class GPSData extends SensorData {
    private double latitude;
    private double longitude;
    private double altitude;
    private Vector3D position; // Relative to start point in meters
}
