package com.trackerapp.repository;

import com.trackerapp.model.HealthReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * Repository for health readings using TimescaleDB hypertable.
 */
@Repository
public interface HealthReadingRepository extends JpaRepository<HealthReading, Long> {

    List<HealthReading> findByUserIdAndMetricTypeOrderByTimeDesc(String userId, String metricType);

    @Query("SELECT h FROM HealthReading h WHERE h.userId = :userId " +
           "AND h.metricType = :metricType AND h.time >= :since ORDER BY h.time ASC")
    List<HealthReading> findRecentReadings(
        @Param("userId") String userId,
        @Param("metricType") String metricType,
        @Param("since") Instant since
    );
}
