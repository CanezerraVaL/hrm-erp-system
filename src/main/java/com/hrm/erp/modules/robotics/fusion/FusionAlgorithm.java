package com.hrm.erp.modules.robotics.fusion;

import com.hrm.erp.modules.robotics.domain.FusedState;
import com.hrm.erp.modules.robotics.domain.SensorData;

import java.util.List;

public interface FusionAlgorithm {
    FusedState fuse(List<SensorData> sensorDataList, FusedState previousState);
}
