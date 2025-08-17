package com.betapp.bet.entity;

import com.betapp.bet.enums.Selection;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Getter
@Setter
@Builder
public class BetSlip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private long eventId;

    @Column(nullable = false)
    private Selection betType;

    @Column(nullable = false)
    private long customerId;

    @Column(nullable = false)
    private int multipleCount;

    @Column(nullable = false)
    private double amount;
}
