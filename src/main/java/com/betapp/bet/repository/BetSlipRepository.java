package com.betapp.bet.repository;

import com.betapp.bet.entity.BetSlip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface BetSlipRepository extends JpaRepository<BetSlip, Long> {
}

