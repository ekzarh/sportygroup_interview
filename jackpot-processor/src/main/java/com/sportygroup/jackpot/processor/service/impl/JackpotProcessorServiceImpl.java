package com.sportygroup.jackpot.processor.service.impl;

import com.sportygroup.jackpot.processor.model.BetEvent;
import com.sportygroup.jackpot.processor.model.JackpotContributionStrategyType;
import com.sportygroup.jackpot.processor.model.entity.JackpotContributionEntity;
import com.sportygroup.jackpot.processor.model.entity.JackpotEntity;
import com.sportygroup.jackpot.processor.model.entity.JackpotRewardEntity;
import com.sportygroup.jackpot.processor.repository.JackpotContributionRepository;
import com.sportygroup.jackpot.processor.repository.JackpotRepository;
import com.sportygroup.jackpot.processor.repository.JackpotRewardRepository;
import com.sportygroup.jackpot.processor.service.JackpotProcessorService;
import com.sportygroup.jackpot.processor.service.RandomService;
import com.sportygroup.jackpot.processor.strategy.ContributionStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.Optional;
import java.util.UUID;

@Service
//using jackpotId as Kafka topic key ensures that all bets related to one Jackpot are processed one by one.
// So the only reason for transaction is to  correct processing in case of instance crash between updating jackpot amount and rewards
@Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRES_NEW)
@RequiredArgsConstructor
@Slf4j
public class JackpotProcessorServiceImpl implements JackpotProcessorService {

    public static final MathContext MC = new MathContext(2, RoundingMode.HALF_EVEN);
    private final JackpotRepository jackpotRepository;
    private final JackpotRewardRepository jackpotRewardRepository;
    private final JackpotContributionRepository jackpotContributionRepository;
    private final RandomService randomService;

    @Override
    public void processBetEvent(BetEvent betEvent) {
        Optional<JackpotEntity> jackpotEntityOptional = jackpotRepository.findById(betEvent.getJackpotId());
        if (jackpotEntityOptional.isPresent()) {
            JackpotEntity jackpotEntity = jackpotEntityOptional.get();
            BigDecimal contributionAmount = calculateContributionAmount(jackpotEntity, betEvent);
            log.info("Jackpot contribution, jackpotId={}, currentPool={}, contributionAmount={}"
                    , jackpotEntity.getJackpotId(), jackpotEntity.getCurrentPool(), contributionAmount);

            jackpotEntity.setCurrentPool(jackpotEntity.getCurrentPool().add(contributionAmount));
            JackpotContributionEntity contributionEntity = JackpotContributionEntity.builder()
                    .betId(betEvent.getBetId())
                    .jackpot(jackpotEntity)
                    .userId(betEvent.getUserId())
                    .stakeAmount(betEvent.getBetAmount())
                    .contributionAmount(contributionAmount)
                    .currentJackpotAmount(jackpotEntity.getCurrentPool())
                    .build();
            jackpotContributionRepository.save(contributionEntity);
            if (getFixedPercentageWin(jackpotEntity, betEvent)) {
                log.info("Bet wins Jackpot! jackpotId={}, betId={}, jackpotAmount={}"
                        , jackpotEntity.getJackpotId(), betEvent.getBetId(), jackpotEntity.getCurrentPool());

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
        } else {
            log.error("JackpotEntity not found by jackpotId={}", betEvent.getJackpotId());
        }
    }

    private BigDecimal calculateContributionAmount(JackpotEntity jackpotEntity, BetEvent betEvent) {
        JackpotContributionStrategyType strategyType = jackpotEntity.getContributionParameters().getContributionStrategyType();
        try {
            ContributionStrategy contributionStrategy = strategyType
                    .getContributionStrategyClass()
                    .getConstructor(JackpotEntity.class, BigDecimal.class).newInstance(jackpotEntity, betEvent.getBetAmount());
            return contributionStrategy.getContributionAmount();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                 NoSuchMethodException e) {
            throw new RuntimeException("Unable to instantiate strategy", e);
        }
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
}
