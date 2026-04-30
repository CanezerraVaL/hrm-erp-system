package com.hrm.erp.modules.robotics.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FusedState {
    private Vector3D position;
    private Vector3D velocity;
    private Quaternion orientation;
    private Instant timestamp;
    private double confidence;
}
