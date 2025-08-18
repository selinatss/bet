package com.betapp.bet.dto.request;

import com.betapp.bet.enums.Selection;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BetSlipRequest(
   @Min(1) Long eventId,
   @NotNull(message = "Bet Type is required") Selection betType,
   @Min(1) long customerId,
   @Min(1) int multipleCount,
   @DecimalMin(value = "0.01", inclusive = true) double amount
) {}