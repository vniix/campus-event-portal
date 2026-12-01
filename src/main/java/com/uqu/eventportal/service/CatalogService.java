package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.WorkshopResponse;
import com.uqu.eventportal.entity.BookingStatus;
import com.uqu.eventportal.entity.Workshop;
import com.uqu.eventportal.entity.WorkshopStatus;
import com.uqu.eventportal.exception.NotFoundException;
import com.uqu.eventportal.repository.BookingRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/** Owner: Durar — F-03 Workshop Catalog & Search (student) */
@Service
public class CatalogService {

    private final WorkshopRepository workshopRepository;
    private final BookingRepository bookingRepository;

    public CatalogService(WorkshopRepository workshopRepository, BookingRepository bookingRepository) {
        this.workshopRepository = workshopRepository;
        this.bookingRepository = bookingRepository;
    }

    /** Published workshops, filtered by title keyword, department and date (each filter is optional). */
    public List<WorkshopResponse> search(String search, String department, LocalDate date) {
        return workshopRepository.findByStatusOrderByStartTimeAsc(WorkshopStatus.PUBLISHED)
                .stream()
                .filter(w -> isBlank(search)
                        || w.getTitle().toLowerCase().contains(search.trim().toLowerCase()))
                .filter(w -> isBlank(department)
                        || department.equalsIgnoreCase(w.getDepartment()))
                .filter(w -> date == null
                        || w.getStartTime().toLocalDate().equals(date))
                .map(this::toResponse)
                .toList();
    }

    /** One published workshop with its remaining seats. */
    public WorkshopResponse details(Long id) {
        Workshop workshop = workshopRepository.findById(id)
                .filter(w -> w.getStatus() == WorkshopStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException("Workshop not found"));
        return toResponse(workshop);
    }

    /** Counts CONFIRMED bookings so the response can show seats remaining. */
    private WorkshopResponse toResponse(Workshop w) {
        long confirmed = bookingRepository.countByWorkshopIdAndBookingStatus(w.getId(), BookingStatus.CONFIRMED);
        return WorkshopResponse.from(w, confirmed);
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}