package com.example.rideshare.controller;

import com.example.rideshare.model.Ride;
import com.example.rideshare.service.RideService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/rides")
public class RideQueryController {

    private final RideService rideService;

    public RideQueryController(RideService rideService) {
        this.rideService = rideService;
    }

    // API 1 — Search rides by pickup OR drop
    // GET /api/v1/rides/search?text=kor
    @GetMapping("/search")
    public List<Ride> search(@RequestParam String text) {
        return rideService.searchByLocation(text);
    }

    // API 2 — Filter rides by distance range
    // GET /api/v1/rides/filter-distance?min=2&max=10
    @GetMapping("/filter-distance")
    public List<Ride> filterDistance(@RequestParam double min,
                                     @RequestParam double max) {
        return rideService.filterByDistance(min, max);
    }

    // API 3 — Filter rides between date range
    // GET /api/v1/rides/filter-date-range?start=2025-01-01&end=2025-01-31
    @GetMapping("/filter-date-range")
    public List<Ride> filterDateRange(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        return rideService.filterByDateRange(start, end);
    }

    // API 4 — Sort rides by fare
    // GET /api/v1/rides/sort?order=asc|desc
    @GetMapping("/sort")
    public List<Ride> sortByFare(@RequestParam(defaultValue = "asc") String order) {
        return rideService.sortByFare(order);
    }

    // API 5 — All rides for a user
    // GET /api/v1/rides/user/{userId}
    @GetMapping("/user/{userId}")
    public List<Ride> ridesForUser(@PathVariable String userId) {
        return rideService.ridesForUser(userId);
    }

    // API 6 — Rides for user by status
    // GET /api/v1/rides/user/{userId}/status/{status}
    @GetMapping("/user/{userId}/status/{status}")
    public List<Ride> ridesForUserByStatus(@PathVariable String userId,
                                           @PathVariable String status) {
        return rideService.ridesForUserByStatus(userId, status);
    }

    // API 8 — Filter by status + keyword
    // GET /api/v1/rides/filter-status?status=COMPLETED&search=kor
    @GetMapping("/filter-status")
    public List<Ride> filterByStatusAndKeyword(@RequestParam String status,
                                               @RequestParam String search) {
        return rideService.filterByStatusAndKeyword(status, search);
    }
}
