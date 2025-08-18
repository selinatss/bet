package com.betapp.bet.service;

import com.betapp.bet.dto.request.EventRequest;
import com.betapp.bet.dto.response.EventResponse;
import com.betapp.bet.entity.Event;
import com.betapp.bet.entity.EventOdd;
import com.betapp.bet.enums.Selection;
import com.betapp.bet.repository.EventOddRepository;
import com.betapp.bet.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyList;

class EventServiceTest {

    @InjectMocks
    private EventService eventService;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private EventOddRepository eventOddRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @DisplayName("Test creating an event")
    @Test
    void testCreateEvent() {
        EventRequest request = new EventRequest(
                "Super League",
                "Fenerbahce",
                "Galatasaray",
                1.5,
                3.0,
                2.5,
                LocalDateTime.now().plusDays(1)
        );

        Event savedEvent = Event.builder()
                .id(1L)
                .league(request.league())
                .homeTeam(request.homeTeam())
                .awayTeam(request.awayTeam())
                .matchStartTime(request.matchStartTime())
                .build();

        when(eventRepository.save(any(Event.class))).thenReturn(savedEvent);
        when(eventOddRepository.save(any(EventOdd.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EventResponse result = eventService.createEvent(request);

        assertNotNull(result);
        assertEquals("Super League", result.league());
        verify(eventRepository, times(1)).save(any(Event.class));
        verify(eventOddRepository, times(3)).save(any(EventOdd.class));
    }

    @DisplayName("Test getting upcoming events")
    @Test
    void testGetUpcomingEvents() {
        Event event = Event.builder()
                .id(1L)
                .league("Super League")
                .homeTeam("Galatasaray")
                .awayTeam("Fenerbahce")
                .matchStartTime(LocalDateTime.now().plusDays(1))
                .build();

        EventOdd odd1 = EventOdd.builder().betType(Selection.HOMEWIN).oddsRatio(1.5).event(event).build();
        EventOdd odd2 = EventOdd.builder().betType(Selection.DRAW).oddsRatio(3.0).event(event).build();

        when(eventRepository.findAll()).thenReturn(List.of(event));
        when(eventOddRepository.findAllByEvent_Id(event.getId())).thenReturn(List.of(odd1, odd2));

        List<EventResponse> responses = eventService.getUpcomingEvents();

        assertEquals(1, responses.size());
        EventResponse response = responses.get(0);
        assertEquals(2, response.odds().size());
        assertEquals("HOMEWIN", response.odds().get(0).betType().name());
        assertEquals(1.5, response.odds().get(0).odd());
    }

    @DisplayName("Test updating odds randomly")
    @Test
    void testUpdateOddsRandomly() {
        EventOdd odd = EventOdd.builder().id(1L).oddsRatio(2.0).build();
        when(eventOddRepository.findAll()).thenReturn(List.of(odd));
        when(eventOddRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        eventService.updateOddsRandomly();

        verify(eventOddRepository, times(1)).saveAll(anyList());
        assertTrue(odd.getOddsRatio() >= 1.01); // Minimum oran kontrolü
    }
}
