package com.trackerapp.repository;

import com.trackerapp.model.TemperatureReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * Repository for BBQ temperature readings using TimescaleDB hypertable.
 */
@Repository
public interface TemperatureReadingRepository extends JpaRepository<TemperatureReading, Long> {

    List<TemperatureReading> findBySessionIdAndProbeIndexOrderByTimeAsc(
        String sessionId, int probeIndex);

    @Query("SELECT t FROM TemperatureReading t WHERE t.sessionId = :sessionId " +
           "AND t.time >= :since ORDER BY t.time ASC")
    List<TemperatureReading> findRecentBySession(
        @Param("sessionId") String sessionId,
        @Param("since") Instant since
    );
}
