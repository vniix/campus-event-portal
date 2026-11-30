package com.uqu.eventportal.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Owner: Lana Asim — role-based authorization tests (WORKING EXAMPLE for the team).
 * Copy this style for your own integration tests.
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void notLoggedIn_cannotCreateWorkshop_returns401() throws Exception {
        mvc.perform(post("/api/workshops").contentType(MediaType.APPLICATION_JSON).content("{}"))
           .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_cannotCreateWorkshop_returns403() throws Exception {
        mvc.perform(post("/api/workshops").contentType(MediaType.APPLICATION_JSON).content("{}"))
           .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void coordinator_cannotBookSeat_returns403() throws Exception {
        mvc.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON).content("{\"workshopId\":1}"))
           .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void invalidWorkshop_returns400() throws Exception {
        // empty title + capacity 0 -> validation error (input-validation test)
        mvc.perform(post("/api/workshops").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"\",\"location\":\"Hall A\",\"maxCapacity\":0}"))
           .andExpect(status().isBadRequest());
    }
}
