package com.betapp.bet.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record EventResponse (
        Long eventId,
        String league,
        String homeTeam,
        String awayTeam,
        LocalDateTime matchStartTime,
        List<EventOddResponse> odds
) {}
