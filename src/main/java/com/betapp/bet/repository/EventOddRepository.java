package com.betapp.bet.repository;

import com.betapp.bet.entity.EventOdd;
import com.betapp.bet.enums.Selection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EventOddRepository extends JpaRepository<EventOdd, Long> {
    Optional<EventOdd> findByEvent_IdAndBetType(Long eventId, Selection betType);

    List<EventOdd> findAllByEvent_Id(Long eventId);

    @Query("SELECT eo.oddsRatio FROM EventOdd eo WHERE eo.event.id = :eventId AND eo.betType = :betType")
    Optional<Double> findOddsRatioByEventIdAndBetType(@Param("eventId") Long eventId,
                                                      @Param("betType") Selection betType);
}
