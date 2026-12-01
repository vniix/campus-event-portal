package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.WorkshopResponse;
import com.uqu.eventportal.entity.BookingStatus;
import com.uqu.eventportal.entity.Workshop;
import com.uqu.eventportal.entity.WorkshopStatus;
import com.uqu.eventportal.exception.NotFoundException;
import com.uqu.eventportal.repository.BookingRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Owner: Durar — Unit tests for F-03 CatalogService (search, filters, details) */
class CatalogServiceTest {

    static {
        // Lets Mockito run on newer JDKs (we develop on JDK 25)
        System.setProperty("net.bytebuddy.experimental", "true");
    }

    private WorkshopRepository workshopRepository;
    private BookingRepository bookingRepository;
    private CatalogService catalogService;

    private final Workshop uiux = workshop("UI/UX Design Basics", "Design", LocalDateTime.of(2026, 12, 10, 15, 0), 30, WorkshopStatus.PUBLISHED);
    private final Workshop python = workshop("Python for Data Science", "Computer Science", LocalDateTime.of(2026, 12, 12, 10, 0), 40, WorkshopStatus.PUBLISHED);
    private final Workshop research = workshop("Research Writing Skills", "Research", LocalDateTime.of(2026, 12, 15, 13, 0), 25, WorkshopStatus.PUBLISHED);

    @BeforeEach
    void setUp() {
        workshopRepository = mock(WorkshopRepository.class);
        bookingRepository = mock(BookingRepository.class);
        catalogService = new CatalogService(workshopRepository, bookingRepository);

        when(workshopRepository.findByStatusOrderByStartTimeAsc(WorkshopStatus.PUBLISHED))
                .thenReturn(List.of(uiux, python, research));
    }

    @Test
    @DisplayName("No filters returns all published workshops")
    void searchWithoutFilters() {
        List<WorkshopResponse> result = catalogService.search(null, null, null);
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("Search by title is case-insensitive")
    void searchByTitle() {
        List<WorkshopResponse> result = catalogService.search("PYTHON", null, null);
        assertEquals(1, result.size());
        assertEquals("Python for Data Science", result.get(0).title());
    }

    @Test
    @DisplayName("Blank search text is ignored")
    void blankSearchIsIgnored() {
        assertEquals(3, catalogService.search("   ", "", null).size());
    }

    @Test
    @DisplayName("Filter by department")
    void filterByDepartment() {
        List<WorkshopResponse> result = catalogService.search(null, "design", null);
        assertEquals(1, result.size());
        assertEquals("UI/UX Design Basics", result.get(0).title());
    }

    @Test
    @DisplayName("Filter by date")
    void filterByDate() {
        List<WorkshopResponse> result = catalogService.search(null, null, LocalDate.of(2026, 12, 15));
        assertEquals(1, result.size());
        assertEquals("Research Writing Skills", result.get(0).title());
    }

    @Test
    @DisplayName("No match returns an empty list")
    void noMatch() {
        assertTrue(catalogService.search("java", "Design", null).isEmpty());
    }

    @Test
    @DisplayName("Seats remaining = capacity - confirmed bookings")
    void seatsRemaining() {
        when(bookingRepository.countByWorkshopIdAndBookingStatus(any(), eq(BookingStatus.CONFIRMED))).thenReturn(5L);
        WorkshopResponse result = catalogService.search("UI/UX", null, null).get(0);
        assertEquals(25, result.seatsRemaining());
    }

    @Test
    @DisplayName("Details of a published workshop")
    void detailsPublished() {
        when(workshopRepository.findById(1L)).thenReturn(Optional.of(python));
        assertEquals("Python for Data Science", catalogService.details(1L).title());
    }

    @Test
    @DisplayName("Details of a draft workshop throws NotFound")
    void detailsDraftIsHidden() {
        Workshop draft = workshop("Cloud Computing Essentials", "Computer Science", LocalDateTime.of(2026, 12, 20, 10, 0), 20, WorkshopStatus.DRAFT);
        when(workshopRepository.findById(4L)).thenReturn(Optional.of(draft));
        assertThrows(NotFoundException.class, () -> catalogService.details(4L));
    }

    @Test
    @DisplayName("Details of a missing workshop throws NotFound")
    void detailsMissing() {
        when(workshopRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> catalogService.details(99L));
    }

    private static Workshop workshop(String title, String department, LocalDateTime start, int capacity, WorkshopStatus status) {
        Workshop w = new Workshop();
        w.setTitle(title);
        w.setDepartment(department);
        w.setLocation("Building 12, Hall A");
        w.setStartTime(start);
        w.setEndTime(start.plusHours(2));
        w.setMaxCapacity(capacity);
        w.setStatus(status);
        return w;
    }
}