package com.sportygroup.jackpot.processor.strategy;

import com.sportygroup.jackpot.processor.model.entity.JackpotEntity;

import java.math.BigDecimal;

public interface ContributionStrategy {
    BigDecimal getContributionAmount(JackpotEntity jackpotEntity, BigDecimal betAmount);
}
