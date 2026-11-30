package com.uqu.eventportal.controller;

import com.uqu.eventportal.entity.BookingStatus;
import com.uqu.eventportal.entity.User;
import com.uqu.eventportal.entity.Workshop;
import com.uqu.eventportal.entity.WorkshopStatus;
import com.uqu.eventportal.repository.BookingRepository;
import com.uqu.eventportal.repository.UserRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookingIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkshopRepository workshopRepository;

    @Autowired
    private BookingRepository bookingRepository;

    private Workshop workshop;

    @BeforeEach
    void setUp() {
        User coordinator = userRepository.findByEmail("coordinator@uqu.edu.sa")
                .orElseThrow();

        workshop = new Workshop();
        workshop.setCoordinator(coordinator);
        workshop.setTitle("Integration Test Workshop");
        workshop.setLocation("Hall A");
        workshop.setStartTime(LocalDateTime.now().plusDays(1));
        workshop.setEndTime(LocalDateTime.now().plusDays(1).plusHours(2));
        workshop.setMaxCapacity(10);
        workshop.setStatus(WorkshopStatus.PUBLISHED);

        workshop = workshopRepository.save(workshop);
    }

    @Test
    @WithMockUser(username = "student@uqu.edu.sa", roles = "STUDENT")
    void studentCanBookWorkshop_returns201() throws Exception {

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"workshopId\":" + workshop.getId() + "}"))
                .andExpect(status().isCreated());

        assertEquals(1, bookingRepository.countByWorkshopIdAndBookingStatus(
                workshop.getId(), BookingStatus.CONFIRMED));
    }

    @Test
    @WithMockUser(username = "student@uqu.edu.sa", roles = "STUDENT")
    void missingWorkshopId_returns400() throws Exception {

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}