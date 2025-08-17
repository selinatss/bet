package com.betapp.bet.dto.request;

import com.betapp.bet.enums.Selection;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;


public record BetSlipRequest(
   @NotNull @Min(1) Long eventId,
   @NotNull Selection betType,
   @NotNull @Min(1) long customerId,
   @NotNull @Min(1) int multipleCount,
   @NotNull @DecimalMin(value = "0.01", inclusive = true) double amount
) {
}
