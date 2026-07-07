package com.sportygroup.jackpot.processor.model;

import com.sportygroup.jackpot.processor.strategy.FixedPercentageJackpotWinStrategy;
import com.sportygroup.jackpot.processor.strategy.IncreasePercentageJackpotWinStrategy;
import com.sportygroup.jackpot.processor.strategy.WinStrategy;
import lombok.Getter;

@Getter
public enum JackpotWinStrategyType {
    FIXED_WIN(FixedPercentageJackpotWinStrategy.class), VARIABLE_INCREASE_WIN(IncreasePercentageJackpotWinStrategy.class);
    private final Class<? extends WinStrategy> contributionStrategyClass;

    JackpotWinStrategyType(Class<? extends WinStrategy> contributionStrategyClass) {
        this.contributionStrategyClass = contributionStrategyClass;
    }
}
