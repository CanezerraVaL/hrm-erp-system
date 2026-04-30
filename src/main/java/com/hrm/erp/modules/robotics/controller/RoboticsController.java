package com.hrm.erp.modules.robotics.controller;

import com.hrm.erp.modules.robotics.domain.FusedState;
import com.hrm.erp.modules.robotics.service.SensorFusionMiddleware;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/robotics")
@RequiredArgsConstructor
@Tag(name = "Robotics Sensor Fusion", description = "Endpoints for retrieving fused sensor data")
public class RoboticsController {

    private final SensorFusionMiddleware middleware;

    @GetMapping("/state")
    @Operation(summary = "Get current fused state")
    public FusedState getCurrentState() {
        return middleware.getCurrentState();
    }

    @GetMapping("/history")
    @Operation(summary = "Get history of fused states")
    public List<FusedState> getHistory() {
        return middleware.getHistory();
    }
}
