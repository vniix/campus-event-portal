package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.WorkshopResponse;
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

    /**
     * TODO (Durar):
     * 1. get PUBLISHED workshops (workshopRepository.findByStatusOrderByStartTimeAsc)
     * 2. filter by search (title contains, ignore case), department, date — any of them can be null
     * 3. for each: confirmed = bookingRepository.countByWorkshopIdAndBookingStatus(id, CONFIRMED)
     * 4. return WorkshopResponse.from(w, confirmed)
     */
    public List<WorkshopResponse> search(String search, String department, LocalDate date) {
        throw new UnsupportedOperationException("TODO");
    }

    /** TODO (Durar): one workshop with seats remaining, NotFoundException if missing or not published. */
    public WorkshopResponse details(Long id) {
        throw new UnsupportedOperationException("TODO");
    }
}
