package com.uqu.eventportal.dto;

/** Owner: Mashael — attendance numbers for one workshop. */
public record ReportResponse(Long workshopId, String title, int capacity, long registered,
                             long waitlisted, long attended, double attendanceRate) {}
