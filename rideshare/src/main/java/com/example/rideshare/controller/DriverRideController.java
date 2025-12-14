package com.example.rideshare.controller;

import com.example.rideshare.model.Ride;
import com.example.rideshare.service.RideService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/driver")
public class DriverRideController {

    private final RideService rideService;

    public DriverRideController(RideService rideService) {
        this.rideService = rideService;
    }

    // API 7 — Driver's active rides
    // GET /api/v1/driver/{driverId}/active-rides
    @GetMapping("/{driverId}/active-rides")
    public List<Ride> activeRides(@PathVariable String driverId) {
        return rideService.activeRidesForDriver(driverId);
    }
}
