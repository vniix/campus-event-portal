package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.WorkshopRequest;
import com.uqu.eventportal.dto.WorkshopResponse;
import com.uqu.eventportal.repository.BookingRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Owner: Lana Qassem — F-02 Event Management (coordinator) */
@Service
public class WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final BookingRepository bookingRepository;
    private final CurrentUserService currentUser;

    public WorkshopService(WorkshopRepository workshopRepository, BookingRepository bookingRepository,
                           CurrentUserService currentUser) {
        this.workshopRepository = workshopRepository;
        this.bookingRepository = bookingRepository;
        this.currentUser = currentUser;
    }

    /**
     * TODO (Lana Qassem):
     * 1. check endTime is after startTime, else throw BusinessRuleException
     * 2. create Workshop, coordinator = currentUser.get(), status = DRAFT
     * 3. save and return WorkshopResponse.from(w, 0)
     */
    @Transactional
    public WorkshopResponse create(WorkshopRequest request) {
        throw new UnsupportedOperationException("TODO");
    }

    /** TODO (Lana Qassem): find workshop (NotFoundException), only its own coordinator may edit, capacity cannot go below confirmed bookings. */
    @Transactional
    public WorkshopResponse update(Long id, WorkshopRequest request) {
        throw new UnsupportedOperationException("TODO");
    }

    /** TODO (Lana Qassem): set status = PUBLISHED so students can see it in the catalog. */
    @Transactional
    public WorkshopResponse publish(Long id) {
        throw new UnsupportedOperationException("TODO");
    }

    /** TODO (Lana Qassem): workshops created by the logged-in coordinator. */
    public List<WorkshopResponse> myWorkshops() {
        throw new UnsupportedOperationException("TODO");
    }
}
