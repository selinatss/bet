package com.betapp.bet.dto.response;

import com.betapp.bet.enums.Selection;

public record BetSlipResponse(long eventId,
                              Selection betType,
                              long customerId,
                              int multipleCount,
                              double amount) {}
