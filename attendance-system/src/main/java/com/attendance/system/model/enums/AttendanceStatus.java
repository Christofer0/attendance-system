package com.attendance.system.model.enums;

public enum AttendanceStatus {
    V,  // Valid — total_work_hours >= work_duration_hours
    A,  // Alfa / Tidak hadir
    S,  // Sakit
    I,  // Izin
    C   // Cuti
}