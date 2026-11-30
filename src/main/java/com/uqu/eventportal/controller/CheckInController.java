package com.uqu.eventportal.controller;

import com.uqu.eventportal.dto.CheckInRequest;
import com.uqu.eventportal.dto.CheckInResponse;
import com.uqu.eventportal.service.CheckInService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/** Owner: Mashael — coordinator only. */
@RestController
@RequestMapping("/api/check-in")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @PostMapping("/verify")
    public CheckInResponse verify(@Valid @RequestBody CheckInRequest request) {
        return checkInService.verify(request);
    }
}
