package com.betapp.bet.controller;

import com.betapp.bet.dto.request.BetSlipRequest;
import com.betapp.bet.dto.response.BetSlipResponse;
import com.betapp.bet.service.BetSlipService;
import com.betapp.bet.service.MockCustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.concurrent.TimeoutException;

@RestController
@RequestMapping("/api/v1/betslip")
@RequiredArgsConstructor
public class BetSlipController {
    private final BetSlipService betSlipService;
    private final MockCustomerService mockCustomerService;

    @PostMapping
    public ResponseEntity<BetSlipResponse> createBet(@RequestHeader("Customer-ID") final Long customerId, @RequestBody @Valid final BetSlipRequest betSlip) throws TimeoutException {
        if (!mockCustomerService.exists(customerId)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
        return ResponseEntity.ok(betSlipService.createBetSlip(betSlip, customerId));
    }
}
