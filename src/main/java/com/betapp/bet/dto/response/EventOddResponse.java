package com.betapp.bet.dto.response;

import com.betapp.bet.enums.Selection;

public record EventOddResponse(Selection betType,
                               double odd) {
}
