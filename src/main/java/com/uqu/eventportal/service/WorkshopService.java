package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.WorkshopRequest;
import com.uqu.eventportal.dto.WorkshopResponse;
import com.uqu.eventportal.entity.BookingStatus;
import com.uqu.eventportal.entity.User;
import com.uqu.eventportal.entity.Workshop;
import com.uqu.eventportal.entity.WorkshopStatus;
import com.uqu.eventportal.exception.BusinessRuleException;
import com.uqu.eventportal.exception.NotFoundException;
import com.uqu.eventportal.repository.BookingRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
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

    // Create a new workshop (starts as DRAFT)
    @Transactional
    public WorkshopResponse create(WorkshopRequest request) {
        // the end time must be after the start time
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BusinessRuleException("End time must be after start time");
        }

        Workshop workshop = new Workshop();
        workshop.setCoordinator(currentUser.get());
        copyRequestToWorkshop(workshop, request);
        workshop.setStatus(WorkshopStatus.DRAFT);

        Workshop saved = workshopRepository.save(workshop);
        return WorkshopResponse.from(saved, 0);
    }

    // Edit a workshop (only the coordinator who created it)
    @Transactional
    public WorkshopResponse update(Long id, WorkshopRequest request) {
        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Workshop not found"));

        // only the owner can edit
        if (!workshop.getCoordinator().getId().equals(currentUser.get().getId())) {
            throw new BusinessRuleException("You can only edit your own workshops");
        }

        if (!request.endTime().isAfter(request.startTime())) {
            throw new BusinessRuleException("End time must be after start time");
        }

        // capacity cannot be less than the confirmed bookings
        long confirmed = bookingRepository.countByWorkshopIdAndBookingStatus(id, BookingStatus.CONFIRMED);
        if (request.maxCapacity() < confirmed) {
            throw new BusinessRuleException("Capacity cannot be less than confirmed bookings (" + confirmed + ")");
        }

        copyRequestToWorkshop(workshop, request);

        Workshop saved = workshopRepository.save(workshop);
        return WorkshopResponse.from(saved, confirmed);
    }

    // Publish a workshop so students can see it in the catalog
    @Transactional
    public WorkshopResponse publish(Long id) {
        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Workshop not found"));

        if (!workshop.getCoordinator().getId().equals(currentUser.get().getId())) {
            throw new BusinessRuleException("You can only publish your own workshops");
        }

        workshop.setStatus(WorkshopStatus.PUBLISHED);
        Workshop saved = workshopRepository.save(workshop);

        long confirmed = bookingRepository.countByWorkshopIdAndBookingStatus(id, BookingStatus.CONFIRMED);
        return WorkshopResponse.from(saved, confirmed);
    }

    // List the workshops of the logged-in coordinator
    @Transactional(readOnly = true)
    public List<WorkshopResponse> myWorkshops() {
        User coordinator = currentUser.get();
        List<Workshop> workshops = workshopRepository.findByCoordinatorIdOrderByStartTimeDesc(coordinator.getId());

        List<WorkshopResponse> result = new ArrayList<>();
        for (Workshop w : workshops) {
            long confirmed = bookingRepository.countByWorkshopIdAndBookingStatus(w.getId(), BookingStatus.CONFIRMED);
            result.add(WorkshopResponse.from(w, confirmed));
        }
        return result;
    }

    // Copies the data from the request into the workshop (used by create and update)
    private void copyRequestToWorkshop(Workshop workshop, WorkshopRequest request) {
        workshop.setTitle(request.title());
        workshop.setDescription(request.description());
        workshop.setDepartment(request.department());
        workshop.setLocation(request.location());
        workshop.setStartTime(request.startTime());
        workshop.setEndTime(request.endTime());
        workshop.setMaxCapacity(request.maxCapacity());
    }
}