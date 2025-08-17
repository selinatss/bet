package com.betapp.bet.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record EventRequest(
        @NotNull String league,
        @NotNull String homeTeam,
        @NotNull String awayTeam,
        @NotNull @DecimalMin(value = "0.01", inclusive = true) double homeWinOdds,
        @NotNull @DecimalMin(value = "0.01", inclusive = true) double drawOdds,
        @NotNull @DecimalMin(value = "0.01", inclusive = true) double awayWinOdds,
        @NotNull LocalDateTime matchStartTime
) {
}
