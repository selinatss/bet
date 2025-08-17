package com.betapp.bet.service;

import com.betapp.bet.dto.request.BetSlipRequest;
import com.betapp.bet.entity.BetSlip;
import com.betapp.bet.entity.EventOdd;
import com.betapp.bet.repository.BetSlipRepository;
import com.betapp.bet.repository.EventOddRepository;
import com.betapp.bet.utils.Constants;
import com.betapp.bet.utils.ErrorMessages;
import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.concurrent.*;

@Service
@RequiredArgsConstructor
public class BetSlipService {
    private final BetSlipRepository betSlipRepository;
    private final EventOddRepository eventOddRepository;
    private final EntityManager entityManager;

    @Value("${bet.timeout-ms}")
    private long betTimeoutMs;

    @Transactional
    public BetSlip createBetSlip(final BetSlipRequest betSlip, final long customerId) throws TimeoutException {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<BetSlip> future = executor.submit(() -> {
            EventOdd currentOdd = eventOddRepository
                    .findByEvent_IdAndBetType(betSlip.eventId(), betSlip.betType())
                    .orElseThrow(() -> new RuntimeException(ErrorMessages.INVALID_BET_TYPE));

            double totalAmount = betSlip.amount() * betSlip.multipleCount();
            if(totalAmount > Constants.MAX_BET_AMOUNT)
                throw new RuntimeException(ErrorMessages.MAXIMUM_BET_AMOUNT_LIMIT_EXCEEDED);

            if(betSlip.multipleCount() > Constants.MAX_MULTIPLE)
                throw new RuntimeException(ErrorMessages.MULTIPLE_COUPON_LIMIT_EXCEEDED);

            BetSlip betSlipEntity = getBetSlipEntity(betSlip, customerId);

            Double currentOddsRatio = eventOddRepository.findOddsRatioByEventIdAndBetType(betSlip.eventId(), betSlip.betType()).get();
            if (!currentOdd.getOddsRatio().equals(currentOddsRatio)) {
                throw new RuntimeException(ErrorMessages.THE_ODDS_HAVE_CHANGED);
            }
            return betSlipRepository.save(betSlipEntity);
        });

        try {
            return future.get(betTimeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new TimeoutException(ErrorMessages.BET_CREATION_PROCESS_TIMEOUT);
        } catch (OptimisticLockException e) {
            throw new RuntimeException(ErrorMessages.THE_ODDS_HAVE_CHANGED);
        } catch (Exception e) {
            throw new RuntimeException(ErrorMessages.AN_ERROR_OCCURRED_WHILE_CREATING_BET + e.getMessage(), e);
        }
        finally {
            executor.shutdown();
        }
    }

    private static BetSlip getBetSlipEntity(BetSlipRequest betSlip, long customerId) {
        return BetSlip.builder()
                .eventId(betSlip.eventId())
                .betType(betSlip.betType())
                .customerId(customerId)
                .amount(betSlip.amount())
                .multipleCount(betSlip.multipleCount())
                .build();
    }
}
