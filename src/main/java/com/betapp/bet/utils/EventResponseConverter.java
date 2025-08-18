package com.betapp.bet.utils;

import com.betapp.bet.dto.request.EventRequest;
import com.betapp.bet.dto.response.EventOddResponse;
import com.betapp.bet.dto.response.EventResponse;
import com.betapp.bet.entity.Event;
import com.betapp.bet.enums.Selection;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EventResponseConverter {

    public static EventResponse getEventResponse(EventRequest event, Event eventEntity) {
        List<EventOddResponse> eventOddResponses = List.of(
                new EventOddResponse(Selection.HOMEWIN, event.awayWinOdds()),
                new EventOddResponse(Selection.DRAW, event.drawOdds()),
                new EventOddResponse(Selection.AWAYWIN, event.awayWinOdds())
        );
        EventResponse eventResponse = new EventResponse(
                eventEntity.getId(),
                eventEntity.getLeague(),
                eventEntity.getHomeTeam(),
                eventEntity.getAwayTeam(),
                eventEntity.getMatchStartTime(),
                eventOddResponses);
        return eventResponse;
    }
}
