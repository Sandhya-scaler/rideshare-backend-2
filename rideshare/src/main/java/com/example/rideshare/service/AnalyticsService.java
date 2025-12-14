package com.example.rideshare.service;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;


import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@Service
public class AnalyticsService {

    private final MongoTemplate template;

    public AnalyticsService(MongoTemplate template) {
        this.template = template;
    }

    // Existing method from notes: total earnings for driver (simple group)
    public Double totalEarnings(String driver) {
        MatchOperation matchStage =
                match(Criteria.where("driverUsername").is(driver));
        GroupOperation groupStage =
                group().sum("fare").as("total");

        Aggregation agg = newAggregation(matchStage, groupStage);

        Document result = template.aggregate(agg, "rides", Document.class)
                .getUniqueMappedResult();

        return result != null ? result.getDouble("total") : 0.0;
    }

    // ---------- API 10 — Rides per day ----------

    // Group by createdDate and count rides, sorted by date
    public List<Document> ridesPerDay() {
        GroupOperation groupStage = group("createdDate")
                .count().as("count");
        SortOperation sortStage = sort(Sort.Direction.ASC, "_id");

        Aggregation agg = newAggregation(groupStage, sortStage);

        return template.aggregate(agg, "rides", Document.class)
                .getMappedResults();
    }

    // ---------- API 11 — Driver summary ----------

    // totalRides, completedRides, cancelledRides, avgDistance, totalFare
    public Document driverSummary(String driverId) {
        MatchOperation matchStage = match(Criteria.where("driverId").is(driverId));

        GroupOperation groupStage = group("driverId")
                .count().as("totalRides")
                .sum(ConditionalOperators.when(Criteria.where("status").is("COMPLETED"))
                        .then(1).otherwise(0)).as("completedRides")
                .sum(ConditionalOperators.when(Criteria.where("status").is("CANCELLED"))
                        .then(1).otherwise(0)).as("cancelledRides")
                .avg("distanceKm").as("avgDistance")
                .sum("fare").as("totalFare");

        ProjectionOperation projectStage = project()
                .andExpression("_id").as("driverId")
                .andInclude("totalRides", "completedRides",
                        "cancelledRides", "avgDistance", "totalFare")
                .andExclude("_id");

        Aggregation agg = newAggregation(matchStage, groupStage, projectStage);

        return template.aggregate(agg, "rides", Document.class)
                .getUniqueMappedResult();
    }

    // ---------- API 12 — User spending ----------

    // Total spent + number of COMPLETED rides for a user
    public Document userSpending(String userId) {
        MatchOperation matchStage = match(
                Criteria.where("userId").is(userId)
                        .and("status").is("COMPLETED"));

        GroupOperation groupStage = group("userId")
                .sum("fare").as("totalSpent")
                .count().as("completedRides");

        ProjectionOperation projectStage = project()
                .andExpression("_id").as("userId")
                .andInclude("totalSpent", "completedRides")
                .andExclude("_id");

        Aggregation agg = newAggregation(matchStage, groupStage, projectStage);

        return template.aggregate(agg, "rides", Document.class)
                .getUniqueMappedResult();
    }

    // ---------- API 13 — Status summary ----------

    // Count rides grouped by status
    public List<Document> statusSummary() {
        GroupOperation groupStage = group("status")
                .count().as("count");

        ProjectionOperation projectStage = project()
                .andExpression("_id").as("status")
                .andInclude("count")
                .andExclude("_id");

        Aggregation agg = newAggregation(groupStage, projectStage);

        return template.aggregate(agg, "rides", Document.class)
                .getMappedResults();
    }

    // ---------- API 14 — Rides on specific date ----------

    // Simple equality on createdDate (LocalDate)
    public List<Document> ridesOnDate(LocalDate date) {
        Criteria c = Criteria.where("createdDate").is(date);
        MatchOperation matchStage = match(c);

        Aggregation agg = newAggregation(matchStage);

        return template.aggregate(agg, "rides", Document.class)
                .getMappedResults();
    }
}
