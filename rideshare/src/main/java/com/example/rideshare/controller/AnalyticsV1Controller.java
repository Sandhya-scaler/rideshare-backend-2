package com.example.rideshare.controller;

import com.example.rideshare.service.AnalyticsService;
import org.bson.Document;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class AnalyticsV1Controller {

    private final AnalyticsService analyticsService;

    public AnalyticsV1Controller(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    // API 10 — Rides per day
    // GET /api/v1/analytics/rides-per-day
    @GetMapping("/analytics/rides-per-day")
    public List<Document> ridesPerDay() {
        return analyticsService.ridesPerDay();
    }

    // API 11 — Driver summary
    // GET /api/v1/analytics/driver/{id}/summary
    @GetMapping("/analytics/driver/{id}/summary")
    public Document driverSummary(@PathVariable("id") String driverId) {
        return analyticsService.driverSummary(driverId);
    }

    // API 12 — User spending
    // GET /api/v1/analytics/user/{id}/spending
    @GetMapping("/analytics/user/{id}/spending")
    public Document userSpending(@PathVariable("id") String userId) {
        return analyticsService.userSpending(userId);
    }

    // API 13 — Status summary
    // GET /api/v1/analytics/status-summary
    @GetMapping("/analytics/status-summary")
    public List<Document> statusSummary() {
        return analyticsService.statusSummary();
    }

    // API 14 — Rides on specific date
    // GET /api/v1/rides/date/{date}
    @GetMapping("/rides/date/{date}")
    public List<Document> ridesOnDate(
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return analyticsService.ridesOnDate(date);
    }
}
