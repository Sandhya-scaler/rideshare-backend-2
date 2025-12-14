package com.example.rideshare.controller;

import com.example.rideshare.model.Ride;
import com.example.rideshare.service.RideService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rides")
public class AdvancedRideController {

    private final RideService rideService;

    public AdvancedRideController(RideService rideService) {
        this.rideService = rideService;
    }

    // API 9 — Advanced search + pagination
    // GET /api/v1/rides/advanced-search
    // ?search=kor&status=REQUESTED&sort=fare&order=asc&page=0&size=10
    @GetMapping("/advanced-search")
    public List<Ride> advancedSearch(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "fare") String sort,
            @RequestParam(required = false, defaultValue = "asc") String order,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {

        return rideService.advancedSearch(search, status, sort, order, page, size);
    }
}
