package com.uqu.eventportal.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Owner: Lana Qassem — attendance_logs table. One booking -> at most one check-in (prevents duplicates). */
@Entity
@Table(name = "attendance_logs")
public class AttendanceLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "scanned_by", nullable = false)
    private User scannedBy;

    @Column(name = "checkin_time", nullable = false)
    private LocalDateTime checkinTime = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "checkin_status", nullable = false, length = 20)
    private CheckInStatus checkinStatus = CheckInStatus.ATTENDED;

    public AttendanceLog() {}

    public AttendanceLog(Booking booking, User scannedBy) {
        this.booking = booking;
        this.scannedBy = scannedBy;
    }

    public Long getId() { return id; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public User getScannedBy() { return scannedBy; }
    public void setScannedBy(User scannedBy) { this.scannedBy = scannedBy; }
    public LocalDateTime getCheckinTime() { return checkinTime; }
    public void setCheckinTime(LocalDateTime checkinTime) { this.checkinTime = checkinTime; }
    public CheckInStatus getCheckinStatus() { return checkinStatus; }
    public void setCheckinStatus(CheckInStatus checkinStatus) { this.checkinStatus = checkinStatus; }
}
