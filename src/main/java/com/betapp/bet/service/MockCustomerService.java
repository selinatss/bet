package com.betapp.bet.service;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class MockCustomerService {
    private static final Map<Long, String> MOCK_CUSTOMERS = Map.of(
            1L, "User1",
            2L, "User2",
            3L, "User3"
    );

    public String getCustomerName(Long customerId) {
        return MOCK_CUSTOMERS.get(customerId);
    }

    public boolean exists(Long customerId) {
        return MOCK_CUSTOMERS.containsKey(customerId);
    }
}
