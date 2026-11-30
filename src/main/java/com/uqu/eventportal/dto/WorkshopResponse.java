package com.uqu.eventportal.dto;

import com.uqu.eventportal.entity.Workshop;
import java.time.LocalDateTime;

/** Workshop data sent to the browser, including remaining seats. */
public record WorkshopResponse(Long id, String title, String description, String department, String location,
                               LocalDateTime startTime, LocalDateTime endTime, int maxCapacity,
                               long seatsRemaining, String status) {
    public static WorkshopResponse from(Workshop w, long confirmedCount) {
        return new WorkshopResponse(w.getId(), w.getTitle(), w.getDescription(), w.getDepartment(), w.getLocation(),
                w.getStartTime(), w.getEndTime(), w.getMaxCapacity(),
                Math.max(0, w.getMaxCapacity() - confirmedCount), w.getStatus().name());
    }
}
