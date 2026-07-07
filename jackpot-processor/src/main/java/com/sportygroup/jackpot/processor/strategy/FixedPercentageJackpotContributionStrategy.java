package com.sportygroup.jackpot.processor.strategy;

import com.sportygroup.jackpot.processor.model.entity.FixedPercentageContributionParametersEntity;
import com.sportygroup.jackpot.processor.model.entity.JackpotEntity;

import java.math.BigDecimal;

public class FixedPercentageJackpotContributionStrategy implements ContributionStrategy {
    private final BigDecimal betAmount;
    private final JackpotEntity jackpotEntity;

    public FixedPercentageJackpotContributionStrategy(JackpotEntity jackpotEntity, BigDecimal betAmount) {
        this.jackpotEntity = jackpotEntity;
        this.betAmount = betAmount;
    }

    @Override
    public BigDecimal getContributionAmount() {
        FixedPercentageContributionParametersEntity contributionParameters =
                (FixedPercentageContributionParametersEntity) jackpotEntity.getContributionParameters();
        return betAmount.multiply(contributionParameters.getFixedPercentage());
    }
}
