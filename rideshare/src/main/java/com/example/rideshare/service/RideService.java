package com.example.rideshare.service;

import com.example.rideshare.model.Ride;
import com.example.rideshare.repository.RideRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class RideService {

    private final RideRepository repo;
    private final MongoTemplate mongoTemplate;

    public RideService(RideRepository repo, MongoTemplate mongoTemplate) {
        this.repo = repo;
        this.mongoTemplate = mongoTemplate;
    }

    // ---------- Core CRUD ----------

    public Ride createRide(String passengerUsername, Ride ride) {
        ride.setPassengerUsername(passengerUsername);
        ride.setStatus("REQUESTED");
        ride.setUserId(passengerUsername);
        if (ride.getCreatedDate() == null) {
            ride.setCreatedDate(LocalDate.now());
        }
        return repo.save(ride);
    }

    @Transactional
    public Ride acceptRide(String id, String driverUsername) {
        Ride r = repo.findById(id).orElseThrow();
        r.setDriverUsername(driverUsername);
        r.setDriverId(driverUsername);
        r.setStatus("ACCEPTED");
        return repo.save(r);
    }

    public Ride completeRide(String id) {
        Ride r = repo.findById(id).orElseThrow();
        r.setStatus("COMPLETED");
        return repo.save(r);
    }

    // ---------- Query APIs 1–8 ----------

    public List<Ride> searchByLocation(String text) {
        Query query = new Query();
        Criteria criteria = new Criteria().orOperator(
                Criteria.where("pickupLocation").regex(text, "i"),
                Criteria.where("dropLocation").regex(text, "i")
        );
        query.addCriteria(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> filterByDistance(double min, double max) {
        Query query = new Query();
        query.addCriteria(Criteria.where("distanceKm").gte(min).lte(max));
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> filterByDateRange(LocalDate start, LocalDate end) {
        Query query = new Query();
        query.addCriteria(Criteria.where("createdDate").gte(start).lte(end));
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> sortByFare(String order) {
        Query query = new Query();
        Sort.Direction dir = "asc".equalsIgnoreCase(order)
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        query.with(Sort.by(dir, "fare"));
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> ridesForUser(String userId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("userId").is(userId));
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> ridesForUserByStatus(String userId, String status) {
        Query query = new Query();
        query.addCriteria(
                Criteria.where("userId").is(userId)
                        .and("status").is(status)
        );
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> activeRidesForDriver(String driverId) {
        Query query = new Query();
        query.addCriteria(
                Criteria.where("driverId").is(driverId)
                        .and("status").is("ACCEPTED")
        );
        return mongoTemplate.find(query, Ride.class);
    }

    public List<Ride> filterByStatusAndKeyword(String status, String search) {
        Query query = new Query();

        Criteria textCriteria = new Criteria().orOperator(
                Criteria.where("pickupLocation").regex(search, "i"),
                Criteria.where("dropLocation").regex(search, "i")
        );

        Criteria combined = new Criteria().andOperator(
                Criteria.where("status").is(status),
                textCriteria
        );

        query.addCriteria(combined);
        return mongoTemplate.find(query, Ride.class);
    }

    // ---------- NEW: API 9 — Advanced search + pagination ----------

    public List<Ride> advancedSearch(String search,
                                     String status,
                                     String sortField,
                                     String order,
                                     int page,
                                     int size) {

        Query query = new Query();

        // Build criteria list based on optional params
        Criteria combined = new Criteria();

        // keyword on pickup OR drop
        if (search != null && !search.isBlank()) {
            Criteria textCriteria = new Criteria().orOperator(
                    Criteria.where("pickupLocation").regex(search, "i"),
                    Criteria.where("dropLocation").regex(search, "i")
            );
            combined = combined.andOperator(textCriteria);
        }

        // status equality
        if (status != null && !status.isBlank()) {
            combined = (combined.getCriteriaObject().isEmpty())
                    ? Criteria.where("status").is(status)
                    : new Criteria().andOperator(
                    combined,
                    Criteria.where("status").is(status)
            );
        }

        if (!combined.getCriteriaObject().isEmpty()) {
            query.addCriteria(combined);
        }

        // Sorting
        if (sortField == null || sortField.isBlank()) {
            sortField = "fare"; // default
        }
        Sort.Direction dir = "asc".equalsIgnoreCase(order)
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        query.with(Sort.by(dir, sortField));

        // Pagination
        Pageable pageable = Pageable.ofSize(size).withPage(page);
        query.with(pageable);

        return mongoTemplate.find(query, Ride.class);
    }
}
