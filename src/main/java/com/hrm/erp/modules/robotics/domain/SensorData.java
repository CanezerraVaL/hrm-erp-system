package com.hrm.erp.modules.robotics.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public abstract class SensorData {
    private String sensorId;
    private Instant timestamp;
}
