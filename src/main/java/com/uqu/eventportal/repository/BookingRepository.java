package com.uqu.eventportal.repository;

import com.uqu.eventportal.entity.Booking;
import com.uqu.eventportal.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    long countByWorkshopIdAndBookingStatus(Long workshopId, BookingStatus status);
    boolean existsByUserIdAndWorkshopIdAndBookingStatusNot(Long userId, Long workshopId, BookingStatus status);
    List<Booking> findByUserIdOrderByBookingTimeDesc(Long userId);
    List<Booking> findByWorkshopId(Long workshopId);
    Optional<Booking> findByQrCodeHash(String qrCodeHash);
    /** Used by the waitlist: first student who joined the waiting list. */
    Optional<Booking> findFirstByWorkshopIdAndBookingStatusOrderByBookingTimeAsc(Long workshopId, BookingStatus status);
}
