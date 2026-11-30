package com.uqu.eventportal.repository;

import com.uqu.eventportal.entity.AttendanceLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceLogRepository extends JpaRepository<AttendanceLog, Long> {
    boolean existsByBookingId(Long bookingId);
    long countByBookingWorkshopId(Long workshopId);
}
