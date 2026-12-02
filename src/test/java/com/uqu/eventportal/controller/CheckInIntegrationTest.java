package com.uqu.eventportal.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Owner: Mashael — integration tests for F-05 (check-in API) and F-08 (reports API):
 * security (who can call it), input validation and error handling.
 */
@SpringBootTest
@AutoConfigureMockMvc
class CheckInIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void notLoggedIn_cannotVerify_returns401() throws Exception {
        mvc.perform(post("/api/check-in/verify").contentType(MediaType.APPLICATION_JSON)
                .content("{\"qrCodeHash\":\"abc123\"}"))
           .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_cannotUseScanner_returns403() throws Exception {
        mvc.perform(post("/api/check-in/verify").contentType(MediaType.APPLICATION_JSON)
                .content("{\"qrCodeHash\":\"abc123\"}"))
           .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void emptyQr_returns400() throws Exception {
        mvc.perform(post("/api/check-in/verify").contentType(MediaType.APPLICATION_JSON)
                .content("{\"qrCodeHash\":\"\"}"))
           .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void unknownQr_returnsNoRegistrationFound() throws Exception {
        mvc.perform(post("/api/check-in/verify").contentType(MediaType.APPLICATION_JSON)
                .content("{\"qrCodeHash\":\"does-not-exist\"}"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.result").value("NOT_FOUND"))
           .andExpect(jsonPath("$.message").value("No Registration Found"));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_cannotSeeReports_returns403() throws Exception {
        mvc.perform(get("/api/reports/1"))
           .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COORDINATOR")
    void reportForUnknownWorkshop_returns404() throws Exception {
        mvc.perform(get("/api/reports/9999"))
           .andExpect(status().isNotFound());
    }
}
