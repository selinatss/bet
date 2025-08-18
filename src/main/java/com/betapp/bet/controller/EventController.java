package com.betapp.bet.controller;

import com.betapp.bet.dto.request.EventRequest;
import com.betapp.bet.dto.response.EventResponse;
import com.betapp.bet.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/v1/event")
@RequiredArgsConstructor
public class EventController {
    private final EventService eventService;

    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@RequestBody @Valid final EventRequest event) {
        return ResponseEntity.ok(eventService.createEvent(event));
    }

    @GetMapping("/bulletin")
    public ResponseEntity<List<EventResponse>> getBulletin() {
        return ResponseEntity.ok(eventService.getUpcomingEvents());
    }


    @GetMapping(path = "/bulletin/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<EventResponse> streamBulletin() {
        return Flux.interval(Duration.ofSeconds(1))
                .flatMap(tick -> Flux.fromIterable(eventService.getUpcomingEvents()));
    }
}
