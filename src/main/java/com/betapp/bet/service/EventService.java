package com.betapp.bet.service;

import com.betapp.bet.dto.request.EventRequest;
import com.betapp.bet.dto.response.EventOddResponse;
import com.betapp.bet.dto.response.EventResponse;
import com.betapp.bet.entity.Event;
import com.betapp.bet.entity.EventOdd;
import com.betapp.bet.enums.Selection;
import com.betapp.bet.repository.EventOddRepository;
import com.betapp.bet.repository.EventRepository;
import com.betapp.bet.utils.EventResponseConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {
    private final EventRepository eventRepository;
    private final EventOddRepository eventOddRepository;
    private final EventResponseConverter eventResponseConverter;
    private final Random random = new Random();

    public EventResponse createEvent(EventRequest event) {
        Event eventEntity = Event.builder()
                .league(event.league())
                .homeTeam(event.homeTeam())
                .awayTeam(event.awayTeam())
                .matchStartTime(event.matchStartTime())
                .build();
        eventRepository.save(eventEntity);

        eventOddRepository.save(getEventOdd(event, eventEntity, Selection.HOMEWIN));
        eventOddRepository.save(getEventOdd(event, eventEntity, Selection.DRAW));
        eventOddRepository.save(getEventOdd(event, eventEntity, Selection.AWAYWIN));

        EventResponse eventResponse = eventResponseConverter.getEventResponse(event, eventEntity);
        return eventResponse;
    }

    public List<EventResponse> getUpcomingEvents() {
        List<Event> events = eventRepository.findAll();
        return events.stream().map(event -> {
            List<EventOddResponse> oddDTOs = eventOddRepository.findAllByEvent_Id(event.getId())
                    .stream()
                    .map(o -> new EventOddResponse(o.getBetType(), o.getOddsRatio()))
                    .collect(Collectors.toList());
            return new EventResponse(
                    event.getId(),
                    event.getLeague(),
                    event.getHomeTeam(),
                    event.getAwayTeam(),
                    event.getMatchStartTime(),
                    oddDTOs
            );
        }).collect(Collectors.toList());
    }


    @Scheduled(fixedRate = 1000) // 1 saniye
    @Transactional
    public void updateOddsRandomly() {
        List<EventOdd> odds = eventOddRepository.findAll();
        for (EventOdd odd : odds) {
            double change = (random.nextDouble() * 0.2) - 0.1;
            double newValue = Math.max(1.01, odd.getOddsRatio() * (1 + change));
            odd.setOddsRatio(Math.round(newValue * 100.0) / 100.0);
        }
        eventOddRepository.saveAll(odds);
    }

    private static EventOdd getEventOdd(EventRequest event, Event eventEntity, Selection selection) {
        return EventOdd.builder()
                .event(eventEntity)
                .betType(selection)
                .oddsRatio(event.awayWinOdds())
                .build();
    }
}
