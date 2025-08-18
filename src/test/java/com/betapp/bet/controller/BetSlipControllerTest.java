package com.betapp.bet.controller;

import com.betapp.bet.dto.request.BetSlipRequest;
import com.betapp.bet.dto.response.BetSlipResponse;
import com.betapp.bet.enums.Selection;
import com.betapp.bet.service.BetSlipService;
import com.betapp.bet.service.MockCustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.concurrent.TimeoutException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class BetSlipControllerTest {

    @Mock
    private BetSlipService betSlipService;

    @Mock
    private MockCustomerService mockCustomerService;

    @InjectMocks
    private BetSlipController betSlipController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @DisplayName("createBet should return 401 Unauthorized when customer does not exist")
    @Test
    void createBetReturnsUnauthorizedWhenCustomerDoesNotExist() throws TimeoutException {
        Long customerId = 1L;
        BetSlipRequest betSlipRequest = new BetSlipRequest(1L, null, 1L, 1, 100.0);

        when(mockCustomerService.exists(customerId)).thenReturn(false);

        ResponseEntity<BetSlipResponse> response = betSlipController.createBet(customerId, betSlipRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNull(response.getBody());
        verify(mockCustomerService, times(1)).exists(customerId);
        verifyNoInteractions(betSlipService);
    }

    @DisplayName("createBet should return 200 OK with BetSlip when customer exists and bet is created")
    @Test
    void createBetReturnsOkWithBetSlipWhenCustomerExistsAndBetIsCreated() throws TimeoutException {
        Long customerId = 1L;
        BetSlipRequest betSlipRequest = new BetSlipRequest(1L, null, 1L, 1, 100.0);
        BetSlipResponse betSlipResponse = new BetSlipResponse(1L, Selection.HOMEWIN, 1, 1,100.0);

        when(mockCustomerService.exists(customerId)).thenReturn(true);
        when(betSlipService.createBetSlip(betSlipRequest, customerId)).thenReturn(betSlipResponse);

        ResponseEntity<BetSlipResponse> response = betSlipController.createBet(customerId, betSlipRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(betSlipResponse, response.getBody());
        verify(mockCustomerService, times(1)).exists(customerId);
        verify(betSlipService, times(1)).createBetSlip(betSlipRequest, customerId);
    }

    @DisplayName("createBet should throw TimeoutException when bet creation exceeds timeout")
    @Test
    void createBetThrowsTimeoutExceptionWhenBetCreationExceedsTimeout() throws TimeoutException {
        Long customerId = 1L;
        BetSlipRequest betSlipRequest = new BetSlipRequest(1L, null, 1L, 1, 100.0);

        when(mockCustomerService.exists(customerId)).thenReturn(true);
        when(betSlipService.createBetSlip(betSlipRequest, customerId)).thenThrow(TimeoutException.class);

        assertThrows(TimeoutException.class, () -> betSlipController.createBet(customerId, betSlipRequest));
        verify(mockCustomerService, times(1)).exists(customerId);
        verify(betSlipService, times(1)).createBetSlip(betSlipRequest, customerId);
    }
}
