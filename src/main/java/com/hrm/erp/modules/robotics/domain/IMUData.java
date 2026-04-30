package com.hrm.erp.modules.robotics.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class IMUData extends SensorData {
    private Vector3D linearAcceleration;
    private Vector3D angularVelocity;
    private Quaternion orientation;
}
