package com.betapp.bet.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record EventRequest(
        @NotBlank(message = "League is required") String league,
        @NotBlank(message = "HomeTeam is required") String homeTeam,
        @NotBlank(message = "AwayTeam is required") String awayTeam,
        @NotNull @DecimalMin(value = "0.01", inclusive = true) double homeWinOdds,
        @NotNull @DecimalMin(value = "0.01", inclusive = true) double drawOdds,
        @NotNull @DecimalMin(value = "0.01", inclusive = true) double awayWinOdds,
        @NotNull(message = "MatchStartTime is required") LocalDateTime matchStartTime
) {}
