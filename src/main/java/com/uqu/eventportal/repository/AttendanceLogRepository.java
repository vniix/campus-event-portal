package com.uqu.eventportal.repository;

import com.uqu.eventportal.entity.AttendanceLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AttendanceLogRepository extends JpaRepository<AttendanceLog, Long> {
    boolean existsByBookingId(Long bookingId);
    long countByBookingWorkshopId(Long workshopId);
    Optional<AttendanceLog> findByBookingId(Long bookingId);
}
