package com.betapp.bet.service;

import com.betapp.bet.dto.request.BetSlipRequest;
import com.betapp.bet.dto.response.BetSlipResponse;
import com.betapp.bet.entity.BetSlip;
import com.betapp.bet.entity.EventOdd;
import com.betapp.bet.enums.Selection;
import com.betapp.bet.repository.BetSlipRepository;
import com.betapp.bet.repository.EventOddRepository;
import com.betapp.bet.utils.Constants;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.Optional;
import java.util.concurrent.TimeoutException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@SpringBootTest
class BetSlipServiceTest {

    @Mock
    private BetSlipRepository betSlipRepository;

    @Mock
    private EventOddRepository eventOddRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private BetSlipService betSlipService;

    private BetSlipRequest betSlipRequest;
    private EventOdd eventOdd;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        betSlipService = new BetSlipService(betSlipRepository, eventOddRepository, entityManager);
        betSlipService.betTimeoutMs = 2000;
        betSlipRequest = new BetSlipRequest(1L, Selection.HOMEWIN, 1, 1, 100.0);
        eventOdd = new EventOdd();
        eventOdd.setOddsRatio(2.0);
    }

    @DisplayName("createBet successfully creates a bet slip")
    @Test
    void createBetSlipSuccess() throws Exception {
        when(eventOddRepository.findByEvent_IdAndBetType(1L, Selection.HOMEWIN))
                .thenReturn(Optional.of(eventOdd));

        when(eventOddRepository.findOddsRatioByEventIdAndBetType(1L, Selection.HOMEWIN))
                .thenReturn(Optional.of(2.0));

        when(betSlipRepository.save(any(BetSlip.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BetSlip saved = BetSlip.builder()
                .eventId(1L)
                .betType(Selection.HOMEWIN)
                .customerId(1L)
                .amount(100.0)
                .multipleCount(1)
                .build();

        when(betSlipRepository.save(any(BetSlip.class))).thenReturn(saved);

        BetSlipResponse result = betSlipService.createBetSlip(betSlipRequest, 10L);

        assertNotNull(result);
        assertEquals(1L, result.eventId());
        assertEquals(Selection.HOMEWIN, result.betType());
        verify(betSlipRepository, times(1)).save(any(BetSlip.class));
    }

    @DisplayName("createBetSlip fails when eventOdd ratio is changed")
    @Test
    void createBetSlipFailsWhenOddsChanged() {
        when(eventOddRepository.findByEvent_IdAndBetType(1L, Selection.HOMEWIN))
                .thenReturn(Optional.of(eventOdd));

        when(eventOddRepository.findOddsRatioByEventIdAndBetType(1L, Selection.HOMEWIN))
                .thenReturn(Optional.of(3.0));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> betSlipService.createBetSlip(betSlipRequest, 10L));

        assertEquals("An error occurred while creating the bet:java.lang.RuntimeException: The odds have changed, please try again.", ex.getMessage());
    }

    @DisplayName("createBetSlip fails when bet amount exceeds limit")
    @Test
    void createBetSlipFailsWhenBetAmountExceedsLimit() {
        BetSlipRequest highBet = new BetSlipRequest(1L, Selection.HOMEWIN,
                1L, 100, 650);

        when(eventOddRepository.findByEvent_IdAndBetType(1L, Selection.HOMEWIN))
                .thenReturn(Optional.of(eventOdd));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> betSlipService.createBetSlip(highBet, 10L));

        assertEquals("An error occurred while creating the bet:java.lang.RuntimeException: Maximum bet amount limit exceeded.", ex.getMessage());
    }

    @DisplayName("createBetSlip fails when multiple coupon limit is exceeded")
    @Test
    void createBetSlipFailsWhenMultipleLimitExceeded() {
        BetSlipRequest invalidMultiple = new BetSlipRequest(1L, Selection.HOMEWIN,
                1L, Constants.MAX_MULTIPLE + 1, 10);

        when(eventOddRepository.findByEvent_IdAndBetType(1L, Selection.HOMEWIN))
                .thenReturn(Optional.of(eventOdd));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> betSlipService.createBetSlip(invalidMultiple, 10L));

        assertEquals("An error occurred while creating the bet:java.lang.RuntimeException: Multiple coupon limit exceeded.", ex.getMessage());
    }

    @DisplayName("createBetSlip fails when eventOdd not found")
    @Test
    void createBetSlipWithTimeout() {
        betSlipService.betTimeoutMs = 0;

        assertThrows(TimeoutException.class,
                () -> betSlipService.createBetSlip(betSlipRequest, 10L));
    }

}
