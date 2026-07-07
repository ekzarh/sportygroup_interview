package com.sportygroup.jackpot.processor.strategy;

import com.sportygroup.jackpot.processor.model.entity.JackpotEntity;
import com.sportygroup.jackpot.processor.model.entity.VariableDecreaseContributionParametersEntity;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Slf4j
public class DecreasePercentageJackpotContributionStrategy implements ContributionStrategy {
    private final BigDecimal betAmount;
    private final JackpotEntity jackpotEntity;

    public DecreasePercentageJackpotContributionStrategy(JackpotEntity jackpotEntity, BigDecimal betAmount) {
        this.jackpotEntity = jackpotEntity;
        this.betAmount = betAmount;
    }

    @Override
    public BigDecimal getContributionAmount() {
        VariableDecreaseContributionParametersEntity contributionParameters =
                (VariableDecreaseContributionParametersEntity) jackpotEntity.getContributionParameters();
        BigDecimal contributionMultiplier = contributionParameters.getStartPercentage();
        BigDecimal contributedPool = jackpotEntity.getCurrentPool().subtract(jackpotEntity.getInitialPool());
        BigDecimal minPercentage = contributionParameters.getMinPercentage();
        BigDecimal decreaseStep = contributionParameters.getDecreaseStep();
        log.debug("Calculating decrease contribution pct contributedPool={}, contributionParameters={}", contributedPool, contributionParameters);
        while (contributionMultiplier.compareTo(minPercentage) > 0
                && contributedPool.subtract(decreaseStep).compareTo(BigDecimal.ZERO) >= 0) {
            contributionMultiplier = contributionMultiplier.subtract(decreaseStep);
            contributedPool = contributedPool.subtract(contributionParameters.getStepAmount());
        }
        log.debug("Result contributionMultiplier={}", contributionMultiplier);
        return betAmount.multiply(contributionMultiplier);
    }
}
