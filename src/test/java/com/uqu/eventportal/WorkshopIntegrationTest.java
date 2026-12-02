package com.uqu.eventportal;

import com.uqu.eventportal.repository.BookingRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Owner: Lana Qassem — Integration tests for F-02 workshop management API (H2 database, full Spring context) */
@SpringBootTest
@AutoConfigureMockMvc
class WorkshopIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private WorkshopRepository workshopRepository;
    @Autowired private BookingRepository bookingRepository;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        workshopRepository.deleteAll();
    }

    // builds a JSON body with a future date so the @Future validation passes
    private String workshopJson(String title, int hoursLong) {
        LocalDateTime start = LocalDateTime.now().plusDays(10).withNano(0);
        LocalDateTime end = start.plusHours(hoursLong);
        return "{\"title\":\"" + title + "\"," +
                "\"description\":\"Test workshop\"," +
                "\"department\":\"Computer Science\"," +
                "\"location\":\"Building 5, Lab 2\"," +
                "\"startTime\":\"" + start + "\"," +
                "\"endTime\":\"" + end + "\"," +
                "\"maxCapacity\":25}";
    }

    @Test
    @DisplayName("POST /api/workshops as coordinator returns 201 and creates a DRAFT")
    @WithMockUser(username = "coordinator@uqu.edu.sa", roles = "COORDINATOR")
    void coordinatorCanCreateWorkshop() throws Exception {
        mockMvc.perform(post("/api/workshops").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(workshopJson("Cloud Computing Essentials", 2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Cloud Computing Essentials"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.seatsRemaining").value(25));
    }

    @Test
    @DisplayName("POST /api/workshops as student is forbidden")
    @WithMockUser(username = "student@uqu.edu.sa", roles = "STUDENT")
    void studentCannotCreateWorkshop() throws Exception {
        mockMvc.perform(post("/api/workshops").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(workshopJson("Not Allowed", 2)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/workshops with an empty title returns 400")
    @WithMockUser(username = "coordinator@uqu.edu.sa", roles = "COORDINATOR")
    void emptyTitleIsRejected() throws Exception {
        mockMvc.perform(post("/api/workshops").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(workshopJson("", 2)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("A published workshop appears in the public catalog")
    @WithMockUser(username = "coordinator@uqu.edu.sa", roles = "COORDINATOR")
    void publishedWorkshopAppearsInCatalog() throws Exception {
        // create the workshop and read its id from the response
        String response = mockMvc.perform(post("/api/workshops").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(workshopJson("Published Workshop", 2)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = response.replaceAll(".*\"id\":(\\d+).*", "$1");

        // publish it
        mockMvc.perform(patch("/api/workshops/{id}/publish", id).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"));

        // now it is visible in the catalog
        mockMvc.perform(get("/api/workshops"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Published Workshop"));
    }
}