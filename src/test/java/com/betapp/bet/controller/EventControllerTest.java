package com.betapp.bet.controller;

import com.betapp.bet.dto.request.EventRequest;
import com.betapp.bet.dto.response.EventOddResponse;
import com.betapp.bet.dto.response.EventResponse;
import com.betapp.bet.enums.Selection;
import com.betapp.bet.service.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.atLeastOnce;


public class EventControllerTest {

    @Mock
    private EventService eventService;

    @InjectMocks
    private EventController eventController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @DisplayName("createEvent should return 200 OK with created Event")
    @Test
    void createEventReturnsOkWithCreatedEvent() {
        EventRequest eventRequest = new EventRequest("League A", "Fenerbahce", "Besiktas", 2.5, 2.0, 3.0, LocalDateTime.now());
        EventResponse eventResponse = new EventResponse(1L, "League A", "Fenerbahce", "Besiktas", LocalDateTime.now(), List.of(new EventOddResponse(Selection.HOMEWIN, 2.5)));
        when(eventService.createEvent(eventRequest)).thenReturn(eventResponse);

        ResponseEntity<EventResponse> response = eventController.createEvent(eventRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(eventResponse, response.getBody());
        verify(eventService, times(1)).createEvent(eventRequest);
    }

    @DisplayName("getBulletin should return 200 OK with list of upcoming events")
    @Test
    void getBulletinReturnsOkWithListOfUpcomingEvents() {
        EventOddResponse eventOddResponse = new EventOddResponse(Selection.HOMEWIN, 2.5);
        List<EventOddResponse> odds = List.of(eventOddResponse);
        EventResponse eventResponse1 = new EventResponse(1L, "League A", "Fenerbahce", "Besiktas", LocalDateTime.now(), odds);
        EventResponse eventResponse2 = new EventResponse(1L, "League A", "Fenerbahce", "Besiktas", LocalDateTime.now(), odds);
        when(eventService.getUpcomingEvents()).thenReturn(List.of(eventResponse1));
        List<EventResponse> eventResponses = List.of(eventResponse1, eventResponse2);
        when(eventService.getUpcomingEvents()).thenReturn(eventResponses);

        ResponseEntity<List<EventResponse>> response = eventController.getBulletin();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(eventResponses, response.getBody());
        verify(eventService, times(1)).getUpcomingEvents();
    }

    @DisplayName("streamBulletin should return a Flux of EventResponse")
    @Test
    void streamBulletinReturnsFluxOfEventResponse() {
        EventOddResponse eventOddResponse = new EventOddResponse(Selection.HOMEWIN, 2.5);
        List<EventOddResponse> odds = List.of(eventOddResponse);
        EventResponse eventResponse1 = new EventResponse(1L, "League A", "Fenerbahce", "Besiktas", LocalDateTime.now(), odds);
        EventResponse eventResponse2 = new EventResponse(1L, "League A", "Fenerbahce", "Besiktas", LocalDateTime.now(), odds);
        List<EventResponse> eventResponses = List.of(eventResponse1, eventResponse2);
        when(eventService.getUpcomingEvents()).thenReturn(eventResponses);

        Flux<EventResponse> result = eventController.streamBulletin();

        StepVerifier.create(result.take(2))
                .expectNext(eventResponses.get(0))
                .expectNext(eventResponses.get(1))
                .verifyComplete();
        verify(eventService, atLeastOnce()).getUpcomingEvents();
    }
}
