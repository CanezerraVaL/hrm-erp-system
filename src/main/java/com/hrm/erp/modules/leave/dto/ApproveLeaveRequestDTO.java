package com.hrm.erp.modules.leave.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApproveLeaveRequestDTO {
    private String status;      // "APPROVED" or "REJECTED"
    private String comments;
}