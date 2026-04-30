package com.hrm.erp.modules.robotics.service;

import com.hrm.erp.modules.robotics.domain.FusedState;
import com.hrm.erp.modules.robotics.domain.SensorData;
import com.hrm.erp.modules.robotics.fusion.FusionAlgorithm;
import com.hrm.erp.modules.robotics.sensor.Sensor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@Slf4j
@RequiredArgsConstructor
public class SensorFusionMiddleware {

    private final List<Sensor<? extends SensorData>> sensors;
    private final FusionAlgorithm fusionAlgorithm;
    
    private FusedState currentFusedState;
    private final List<FusedState> history = new CopyOnWriteArrayList<>();

    @Scheduled(fixedRate = 100) // 10Hz fusion rate
    public void processSensorData() {
        List<SensorData> latestData = new ArrayList<>();
        for (Sensor<? extends SensorData> sensor : sensors) {
            latestData.add(sensor.getLatestData());
        }

        currentFusedState = fusionAlgorithm.fuse(latestData, currentFusedState);
        history.add(currentFusedState);
        
        // Keep history manageable
        if (history.size() > 100) {
            history.remove(0);
        }
        
        log.debug("Updated Fused State: {}", currentFusedState);
    }

    public FusedState getCurrentState() {
        return currentFusedState;
    }

    public List<FusedState> getHistory() {
        return new ArrayList<>(history);
    }
}
