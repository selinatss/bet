package com.betapp.bet.repository;


import com.betapp.bet.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    @Query("SELECT e FROM Event e WHERE e.matchStartTime > CURRENT_TIMESTAMP")
    List<Event> findUpcomingEvents();
}
