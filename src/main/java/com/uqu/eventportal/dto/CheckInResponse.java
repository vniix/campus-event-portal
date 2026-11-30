package com.uqu.eventportal.dto;

/** Owner: Mashael — result shown on the scanner screen. result = ADMITTED | NOT_FOUND | ALREADY_CHECKED_IN | WRONG_WORKSHOP | NOT_CONFIRMED */
public record CheckInResponse(String result, String message, String studentName, String workshopTitle) {}
