package com.uqu.eventportal;

import com.uqu.eventportal.entity.User;
import com.uqu.eventportal.entity.Workshop;
import com.uqu.eventportal.entity.WorkshopStatus;
import com.uqu.eventportal.repository.BookingRepository;
import com.uqu.eventportal.repository.UserRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Owner: Durar — Integration tests for F-03 catalog API (H2 database, full Spring context) */
@SpringBootTest
@AutoConfigureMockMvc
class CatalogIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private WorkshopRepository workshopRepository;
    @Autowired private BookingRepository bookingRepository;
    @Autowired private UserRepository userRepository;

    private Long pythonId;
    private Long draftId;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        workshopRepository.deleteAll();

        // DataSeeder creates this coordinator on startup
        User coordinator = userRepository.findByEmail("coordinator@uqu.edu.sa").orElseThrow();

        save(coordinator, "UI/UX Design Basics", "Design", LocalDateTime.of(2026, 12, 10, 15, 0), WorkshopStatus.PUBLISHED);
        pythonId = save(coordinator, "Python for Data Science", "Computer Science", LocalDateTime.of(2026, 12, 12, 10, 0), WorkshopStatus.PUBLISHED).getId();
        draftId = save(coordinator, "Cloud Computing Essentials", "Computer Science", LocalDateTime.of(2026, 12, 20, 10, 0), WorkshopStatus.DRAFT).getId();
    }

    @Test
    @DisplayName("GET /api/workshops is public and hides drafts")
    void listShowsOnlyPublished() throws Exception {
        mockMvc.perform(get("/api/workshops"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("UI/UX Design Basics"))
                .andExpect(jsonPath("$[1].title").value("Python for Data Science"));
    }

    @Test
    @DisplayName("Search, department and date filters work through the API")
    void filtersWork() throws Exception {
        mockMvc.perform(get("/api/workshops").param("search", "python"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Python for Data Science"));

        mockMvc.perform(get("/api/workshops").param("department", "Design"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("UI/UX Design Basics"));

        mockMvc.perform(get("/api/workshops").param("date", "2026-12-12"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Python for Data Science"));
    }

    @Test
    @DisplayName("GET /api/workshops/{id} returns details with seats remaining")
    void detailsOfPublished() throws Exception {
        mockMvc.perform(get("/api/workshops/{id}", pythonId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Python for Data Science"))
                .andExpect(jsonPath("$.seatsRemaining").value(30));
    }

    @Test
    @DisplayName("Draft workshop details return 404")
    void draftReturns404() throws Exception {
        mockMvc.perform(get("/api/workshops/{id}", draftId))
                .andExpect(status().isNotFound());
    }

    private Workshop save(User coordinator, String title, String department, LocalDateTime start, WorkshopStatus status) {
        Workshop w = new Workshop();
        w.setCoordinator(coordinator);
        w.setTitle(title);
        w.setDescription("Sample workshop for testing");
        w.setDepartment(department);
        w.setLocation("Building 12, Hall A");
        w.setStartTime(start);
        w.setEndTime(start.plusHours(2));
        w.setMaxCapacity(30);
        w.setStatus(status);
        return workshopRepository.save(w);
    }
}