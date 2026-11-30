package com.uqu.eventportal.controller;

import com.uqu.eventportal.dto.WorkshopRequest;
import com.uqu.eventportal.dto.WorkshopResponse;
import com.uqu.eventportal.service.CatalogService;
import com.uqu.eventportal.service.WorkshopService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/workshops")
public class WorkshopController {

    private final CatalogService catalogService;
    private final WorkshopService workshopService;

    public WorkshopController(CatalogService catalogService, WorkshopService workshopService) {
        this.catalogService = catalogService;
        this.workshopService = workshopService;
    }

    // ===== Durar — F-03 catalog (public) =====
    @GetMapping
    public List<WorkshopResponse> catalog(@RequestParam(required = false) String search,
                                          @RequestParam(required = false) String department,
                                          @RequestParam(required = false)
                                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return catalogService.search(search, department, date);
    }

    @GetMapping("/{id}")
    public WorkshopResponse details(@PathVariable Long id) {
        return catalogService.details(id);
    }

    // ===== Lana Qassem — F-02 management (coordinator only) =====
    @GetMapping("/mine")
    public List<WorkshopResponse> mine() {
        return workshopService.myWorkshops();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkshopResponse create(@Valid @RequestBody WorkshopRequest request) {
        return workshopService.create(request);
    }

    @PutMapping("/{id}")
    public WorkshopResponse update(@PathVariable Long id, @Valid @RequestBody WorkshopRequest request) {
        return workshopService.update(id, request);
    }

    @PatchMapping("/{id}/publish")
    public WorkshopResponse publish(@PathVariable Long id) {
        return workshopService.publish(id);
    }
}
