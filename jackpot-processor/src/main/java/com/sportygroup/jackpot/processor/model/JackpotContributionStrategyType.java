package com.sportygroup.jackpot.processor.model;

import com.sportygroup.jackpot.processor.strategy.ContributionStrategy;
import com.sportygroup.jackpot.processor.strategy.DecreasePercentageJackpotContributionStrategy;
import com.sportygroup.jackpot.processor.strategy.FixedPercentageJackpotContributionStrategy;
import lombok.Getter;

@Getter
public enum JackpotContributionStrategyType {
    FIXED_PERCENTAGE(FixedPercentageJackpotContributionStrategy.class), VARIABLE_DECREASE(DecreasePercentageJackpotContributionStrategy.class);
    private final Class<? extends ContributionStrategy> contributionStrategyClass;

    JackpotContributionStrategyType(Class<? extends ContributionStrategy> contributionStrategyClass) {
        this.contributionStrategyClass = contributionStrategyClass;
    }
}
