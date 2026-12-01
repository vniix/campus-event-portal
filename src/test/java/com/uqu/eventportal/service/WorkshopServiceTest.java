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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkshopServiceTest {

    @Mock
    private WorkshopRepository workshopRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private CurrentUserService currentUser;

    @InjectMocks
    private WorkshopService workshopService;

    // helper: builds a valid request
    private WorkshopRequest validRequest() {
        LocalDateTime start = LocalDateTime.now().plusDays(5);
        return new WorkshopRequest("UI/UX Basics", "Intro workshop", "CS", "Hall 1",
                start, start.plusHours(2), 30);
    }

    @Test
    void createShouldSaveDraftWorkshop() {
        User coordinator = mock(User.class);
        when(currentUser.get()).thenReturn(coordinator);
        when(workshopRepository.save(any(Workshop.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WorkshopResponse response = workshopService.create(validRequest());

        assertEquals("DRAFT", response.status());
        assertEquals("UI/UX Basics", response.title());
        assertEquals(30, response.seatsRemaining());
    }

    @Test
    void createWithEndBeforeStartShouldThrowException() {
        LocalDateTime start = LocalDateTime.now().plusDays(5);
        WorkshopRequest bad = new WorkshopRequest("Title", "Desc", "CS", "Hall 1",
                start, start.minusHours(1), 30);

        assertThrows(BusinessRuleException.class, () -> workshopService.create(bad));

        verify(workshopRepository, never()).save(any(Workshop.class));
    }

    @Test
    void updateByOwnerShouldSucceed() {
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(1L);

        Workshop workshop = new Workshop();
        workshop.setCoordinator(owner);

        when(workshopRepository.findById(1L)).thenReturn(Optional.of(workshop));
        when(currentUser.get()).thenReturn(owner);
        when(bookingRepository.countByWorkshopIdAndBookingStatus(1L, BookingStatus.CONFIRMED)).thenReturn(5L);
        when(workshopRepository.save(any(Workshop.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WorkshopResponse response = workshopService.update(1L, validRequest());

        assertEquals("UI/UX Basics", response.title());
        assertEquals(25, response.seatsRemaining());
    }

    @Test
    void updateByAnotherCoordinatorShouldThrowException() {
        User owner = mock(User.class);
        User other = mock(User.class);
        when(owner.getId()).thenReturn(1L);
        when(other.getId()).thenReturn(2L);

        Workshop workshop = new Workshop();
        workshop.setCoordinator(owner);

        when(workshopRepository.findById(1L)).thenReturn(Optional.of(workshop));
        when(currentUser.get()).thenReturn(other);

        assertThrows(BusinessRuleException.class, () -> workshopService.update(1L, validRequest()));

        verify(workshopRepository, never()).save(any(Workshop.class));
    }

    @Test
    void updateCapacityBelowConfirmedBookingsShouldThrowException() {
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(1L);

        Workshop workshop = new Workshop();
        workshop.setCoordinator(owner);

        when(workshopRepository.findById(1L)).thenReturn(Optional.of(workshop));
        when(currentUser.get()).thenReturn(owner);
        // 40 confirmed bookings but the new capacity is only 30
        when(bookingRepository.countByWorkshopIdAndBookingStatus(1L, BookingStatus.CONFIRMED)).thenReturn(40L);

        assertThrows(BusinessRuleException.class, () -> workshopService.update(1L, validRequest()));

        verify(workshopRepository, never()).save(any(Workshop.class));
    }

    @Test
    void updateMissingWorkshopShouldThrowException() {
        when(workshopRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> workshopService.update(1L, validRequest()));
    }

    @Test
    void publishShouldSetStatusPublished() {
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(1L);

        Workshop workshop = new Workshop();
        workshop.setCoordinator(owner);
        workshop.setMaxCapacity(30);

        when(workshopRepository.findById(1L)).thenReturn(Optional.of(workshop));
        when(currentUser.get()).thenReturn(owner);
        when(workshopRepository.save(any(Workshop.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WorkshopResponse response = workshopService.publish(1L);

        assertEquals("PUBLISHED", response.status());
    }

    @Test
    void myWorkshopsShouldReturnOnlyCurrentCoordinatorWorkshops() {
        User coordinator = mock(User.class);
        when(coordinator.getId()).thenReturn(1L);
        when(currentUser.get()).thenReturn(coordinator);

        Workshop w = new Workshop();
        w.setTitle("My workshop");
        w.setMaxCapacity(20);
        w.setStatus(WorkshopStatus.PUBLISHED);

        when(workshopRepository.findByCoordinatorIdOrderByStartTimeDesc(1L)).thenReturn(List.of(w));

        List<WorkshopResponse> result = workshopService.myWorkshops();

        assertEquals(1, result.size());
        assertEquals("My workshop", result.get(0).title());
    }
}
