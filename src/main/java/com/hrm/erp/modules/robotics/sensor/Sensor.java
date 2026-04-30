package com.hrm.erp.modules.robotics.sensor;

import com.hrm.erp.modules.robotics.domain.SensorData;

public interface Sensor<T extends SensorData> {
    String getSensorId();
    T getLatestData();
    void start();
    void stop();
}
