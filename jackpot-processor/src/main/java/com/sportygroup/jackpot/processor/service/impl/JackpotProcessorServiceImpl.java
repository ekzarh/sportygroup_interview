package com.sportygroup.jackpot.processor.service.impl;

import com.sportygroup.jackpot.common.model.entity.JackpotRewardEntity;
import com.sportygroup.jackpot.common.model.event.BetEvent;
import com.sportygroup.jackpot.common.repository.JackpotRewardRepository;
import com.sportygroup.jackpot.processor.model.JackpotContributionStrategyType;
import com.sportygroup.jackpot.processor.model.JackpotWinStrategyType;
import com.sportygroup.jackpot.processor.model.entity.JackpotContributionEntity;
import com.sportygroup.jackpot.processor.model.entity.JackpotEntity;
import com.sportygroup.jackpot.processor.repository.JackpotContributionRepository;
import com.sportygroup.jackpot.processor.repository.JackpotRepository;
import com.sportygroup.jackpot.processor.service.JackpotProcessorService;
import com.sportygroup.jackpot.processor.service.RandomService;
import com.sportygroup.jackpot.processor.strategy.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static com.sportygroup.jackpot.processor.model.JackpotContributionStrategyType.FIXED_PERCENTAGE;
import static com.sportygroup.jackpot.processor.model.JackpotContributionStrategyType.VARIABLE_DECREASE;

@Service
//using jackpotId as Kafka topic key ensures that all bets related to one Jackpot are processed one by one.
// So the only reason for transaction is to  correct processing in case of instance crash between updating jackpot amount and rewards
@Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRES_NEW)
@Slf4j
public class JackpotProcessorServiceImpl implements JackpotProcessorService {

    private final JackpotRepository jackpotRepository;
    private final JackpotRewardRepository jackpotRewardRepository;
    private final JackpotContributionRepository jackpotContributionRepository;
    private final Map<JackpotContributionStrategyType, ContributionStrategy> contributionStrategies;
    private final Map<JackpotWinStrategyType, WinStrategy> winStrategies;

    public JackpotProcessorServiceImpl(JackpotRepository jackpotRepository, JackpotRewardRepository jackpotRewardRepository, JackpotContributionRepository jackpotContributionRepository, RandomService randomService) {
        this.jackpotRepository = jackpotRepository;
        this.jackpotRewardRepository = jackpotRewardRepository;
        this.jackpotContributionRepository = jackpotContributionRepository;
        this.contributionStrategies = Map.of(FIXED_PERCENTAGE, new FixedPercentageJackpotContributionStrategy(),
                VARIABLE_DECREASE, new DecreasePercentageJackpotContributionStrategy()
        );
        this.winStrategies = Map.of(JackpotWinStrategyType.FIXED_WIN, new FixedPercentageJackpotWinStrategy(randomService),
                JackpotWinStrategyType.VARIABLE_INCREASE_WIN, new IncreasePercentageJackpotWinStrategy(randomService));
    }

    @Override
    public void processBetEvent(BetEvent betEvent) {
        Optional<JackpotEntity> jackpotEntityOptional = jackpotRepository.findById(betEvent.getJackpotId());
        if (jackpotEntityOptional.isPresent()) {
            JackpotEntity jackpotEntity = jackpotEntityOptional.get();
            BigDecimal contributionAmount = calculateContributionAmount(jackpotEntity, betEvent);
            log.info("Jackpot contribution, jackpotId={}, currentPool={}, contributionAmount={}"
                    , jackpotEntity.getJackpotId(), jackpotEntity.getCurrentPool(), contributionAmount);

            jackpotEntity.setCurrentPool(jackpotEntity.getCurrentPool().add(contributionAmount));
            JackpotContributionEntity contributionEntity = createContributionEntity(betEvent, jackpotEntity, contributionAmount);
            jackpotContributionRepository.save(contributionEntity);
            if (doesBetWin(jackpotEntity)) {
                log.info("Bet wins Jackpot! jackpotId={}, betId={}, jackpotAmount={}"
                        , jackpotEntity.getJackpotId(), betEvent.getBetId(), jackpotEntity.getCurrentPool());

                JackpotRewardEntity rewardEntity = createRewardEntity(betEvent, jackpotEntity);

                jackpotEntity.setCurrentPool(jackpotEntity.getInitialPool());
                jackpotRewardRepository.save(rewardEntity);
            }
            jackpotRepository.save(jackpotEntity);
        } else {
            log.error("JackpotEntity not found by jackpotId={}", betEvent.getJackpotId());
        }
    }

    private static JackpotRewardEntity createRewardEntity(BetEvent betEvent, JackpotEntity jackpotEntity) {
        return JackpotRewardEntity.builder()
                .betId(betEvent.getBetId())
                .userId(betEvent.getUserId())
                .jackpotId(jackpotEntity.getJackpotId())
                .rewardAmount(jackpotEntity.getCurrentPool())
                .build();
    }

    private static JackpotContributionEntity createContributionEntity(BetEvent betEvent, JackpotEntity jackpotEntity, BigDecimal contributionAmount) {
        return JackpotContributionEntity.builder()
                .betId(betEvent.getBetId())
                .jackpot(jackpotEntity)
                .userId(betEvent.getUserId())
                .stakeAmount(betEvent.getBetAmount())
                .contributionAmount(contributionAmount)
                .currentJackpotAmount(jackpotEntity.getCurrentPool())
                .build();
    }

    private BigDecimal calculateContributionAmount(JackpotEntity jackpotEntity, BetEvent betEvent) {
        JackpotContributionStrategyType strategyType = jackpotEntity.getContributionParameters().getContributionStrategyType();
        ContributionStrategy contributionStrategy = contributionStrategies.get(strategyType);
        return contributionStrategy.getContributionAmount(jackpotEntity, betEvent.getBetAmount());
    }

    public boolean doesBetWin(JackpotEntity jackpotEntity) {
        JackpotWinStrategyType strategyType = jackpotEntity.getWinParameters().getWinStrategyType();
        WinStrategy contributionStrategy = winStrategies.get(strategyType);
        return contributionStrategy.isWinningBet(jackpotEntity);
    }
}
