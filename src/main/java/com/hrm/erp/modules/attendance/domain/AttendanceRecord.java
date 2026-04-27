package com.hrm.erp.modules.attendance.domain;

import com.hrm.erp.modules.employee.domain.Employee;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "attendance_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Column(name = "punch_in_time")
    private Instant punchInTime;

    @Column(name = "punch_out_time")
    private Instant punchOutTime;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AttendanceStatus status = AttendanceStatus.PENDING;

    @Builder.Default
    @Column(name = "late_minutes")
    private Integer lateMinutes = 0;

    @Builder.Default
    @Column(name = "work_duration_minutes")
    private Integer workDurationMinutes = 0;

    @Column(name = "punch_in_ip", length = 45)
    private String punchInIp;

    @Column(name = "punch_out_ip", length = 45)
    private String punchOutIp;

    @Column(name = "device_info", length = 255)
    private String deviceInfo;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP")
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", columnDefinition = "TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP")
    private Instant updatedAt;

    public boolean isCheckedIn() {
        return this.punchInTime != null;
    }

    public boolean isCheckedOut() {
        return this.punchOutTime != null;
    }
}