package com.hrm.erp.modules.robotics.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Quaternion {
    private double w;
    private double x;
    private double y;
    private double z;

    public static Quaternion identity() {
        return new Quaternion(1.0, 0.0, 0.0, 0.0);
    }
}
