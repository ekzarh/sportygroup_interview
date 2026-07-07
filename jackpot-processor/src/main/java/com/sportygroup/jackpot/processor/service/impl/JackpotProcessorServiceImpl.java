package com.sportygroup.jackpot.processor.service.impl;

import com.sportygroup.jackpot.processor.model.BetEvent;
import com.sportygroup.jackpot.processor.model.entity.JackpotEntity;
import com.sportygroup.jackpot.processor.model.entity.JackpotRewardEntity;
import com.sportygroup.jackpot.processor.repository.JackpotRepository;
import com.sportygroup.jackpot.processor.repository.JackpotRewardRepository;
import com.sportygroup.jackpot.processor.service.JackpotProcessorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import static java.time.temporal.ChronoUnit.MILLIS;

@Service
//using jackpotId as Kafka topic key ensures that all bets related to one Jackpot are processed one by one.
// So the only reason for transaction is to  correct processing in case of instance crash between updating jackpot amount and rewards
//@Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRES_NEW)
@Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED)
@RequiredArgsConstructor
@Slf4j
public class JackpotProcessorServiceImpl implements JackpotProcessorService {

    public static final MathContext MC = new MathContext(2, RoundingMode.HALF_EVEN);
    private final JackpotRepository jackpotRepository;
    private final JackpotRewardRepository jackpotRewardRepository;
    private final Clock clock;

    @Override
    public void processBetEvent(BetEvent betEvent) {
        JackpotEntity jackpotEntity = jackpotRepository.findById(betEvent.getJackpotId()).orElseThrow();
        BigDecimal contributionAmount = getFixedPercentageContribution(jackpotEntity, betEvent);
        log.info("Jackpot contribution, jackpotId={}, currentPool={}, contributionAmount={}", jackpotEntity.getJackpotId(), jackpotEntity.getCurrentPool(), contributionAmount);
        jackpotEntity.setCurrentPool(jackpotEntity.getCurrentPool().add(contributionAmount));
        if (getFixedPercentageWin(jackpotEntity, betEvent)) {
            log.info("Bet wins Jackpot! k={}, betId={}, jackpotAmount={}", jackpotEntity.getJackpotId(), betEvent.getBetId(), jackpotEntity.getCurrentPool());
            JackpotRewardEntity rewardEntity = JackpotRewardEntity.builder()
                    .betId(betEvent.getBetId())
                    .userId(betEvent.getUserId())
                    .jackpot(jackpotEntity)
                    //TODO check if copy needed
                    .rewardAmount(new BigDecimal(jackpotEntity.getCurrentPool().toString()))
                    .build();

            jackpotEntity.setCurrentPool(jackpotEntity.getInitialPool());
            jackpotRewardRepository.save(rewardEntity);
        }
        jackpotRepository.save(jackpotEntity);
    }

    private BigDecimal getFixedPercentageContribution(JackpotEntity jackpotEntity, BetEvent betEvent) {
        BigDecimal fixedPercentage = BigDecimal.valueOf(45, 2);
        return betEvent.getBetAmount().multiply(fixedPercentage, MC);
    }

    public boolean getFixedPercentageWin(JackpotEntity jackpotEntity, BetEvent betEvent) {
        SecureRandom random = new SecureRandom(UUID.randomUUID().toString().getBytes());
        // 100%
        // 0.0001 percent is one in million
        // 0.000001
        //percentage is 30% aka 0.3 aka 300k from million
        BigDecimal fixedPercentage = BigDecimal.valueOf(400000, 6);
        BigDecimal chance = BigDecimal.valueOf(random.nextLong(1000000), 6);
        return fixedPercentage.compareTo(chance) > 0;
    }

    public static String nowInUTC(Clock clock) {
        return ZonedDateTime.now(clock).truncatedTo(MILLIS).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }
}
