package com.sportygroup.jackpot.processor.strategy;

import com.sportygroup.jackpot.processor.model.entity.FixedPercentageWinParametersEntity;
import com.sportygroup.jackpot.processor.model.entity.JackpotEntity;
import com.sportygroup.jackpot.processor.service.RandomService;

import java.math.BigDecimal;

import static com.sportygroup.jackpot.processor.service.RandomService.MILLION;

public class FixedPercentageJackpotWinStrategy implements WinStrategy {
    private final JackpotEntity jackpotEntity;
    private final RandomService randomService;

    public FixedPercentageJackpotWinStrategy(JackpotEntity jackpotEntity, RandomService randomService) {
        this.jackpotEntity = jackpotEntity;
        this.randomService = randomService;
    }

    @Override
    public boolean isWinningBet() {
        FixedPercentageWinParametersEntity winParameters =
                (FixedPercentageWinParametersEntity) jackpotEntity.getWinParameters();
        BigDecimal fixedPercentage = winParameters.getFixedPercentage();
        BigDecimal chance = fixedPercentage.multiply(MILLION);
        BigDecimal roll = randomService.getRandom(MILLION.longValue());
        return roll.compareTo(chance) < 0;
    }
}
