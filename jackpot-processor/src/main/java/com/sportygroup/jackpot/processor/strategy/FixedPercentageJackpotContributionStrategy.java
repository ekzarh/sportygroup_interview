package com.sportygroup.jackpot.processor.strategy;

import com.sportygroup.jackpot.processor.model.entity.FixedPercentageContributionParametersEntity;
import com.sportygroup.jackpot.processor.model.entity.JackpotEntity;

import java.math.BigDecimal;

public class FixedPercentageJackpotContributionStrategy implements ContributionStrategy {
    @Override
    public BigDecimal getContributionAmount(JackpotEntity jackpotEntity, BigDecimal betAmount) {
        FixedPercentageContributionParametersEntity contributionParameters =
                (FixedPercentageContributionParametersEntity) jackpotEntity.getContributionParameters();
        return betAmount.multiply(contributionParameters.getFixedPercentage());
    }
}
