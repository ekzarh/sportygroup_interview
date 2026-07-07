package com.sportygroup.jackpot.processor.strategy;

import com.sportygroup.jackpot.processor.model.entity.JackpotEntity;
import com.sportygroup.jackpot.processor.model.entity.VariableIncreaseWinParametersEntity;
import com.sportygroup.jackpot.processor.service.RandomService;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static com.sportygroup.jackpot.processor.service.RandomService.MILLION;

@Slf4j
public class IncreasePercentageJackpotWinStrategy implements WinStrategy {
    private final JackpotEntity jackpotEntity;
    private final RandomService randomService;

    public IncreasePercentageJackpotWinStrategy(JackpotEntity jackpotEntity, RandomService randomService) {
        this.jackpotEntity = jackpotEntity;
        this.randomService = randomService;
    }

    @Override
    public boolean isWinningBet() {
        VariableIncreaseWinParametersEntity contributionParameters =
                (VariableIncreaseWinParametersEntity) jackpotEntity.getWinParameters();

        BigDecimal jackpotLimit = contributionParameters.getJackpotLimit();
        BigDecimal currentJackpot = jackpotEntity.getCurrentPool();
        BigDecimal startPercentage = contributionParameters.getStartPercentage();
        log.debug("Calculating variable percentage startPercentage={}, jackpotLimit={}, currentJackpot={}", startPercentage, jackpotLimit, currentJackpot);

        BigDecimal variablePercentage = currentJackpot.multiply(MILLION).divide(jackpotLimit, RoundingMode.HALF_UP);
        if (variablePercentage.compareTo(BigDecimal.ONE) > 0) {
            variablePercentage = BigDecimal.ONE;
        } else if (variablePercentage.compareTo(startPercentage) < 0) {
            variablePercentage = startPercentage;
        }
        BigDecimal chance = variablePercentage.multiply(MILLION);
        BigDecimal roll = randomService.getRandom(MILLION.longValue());
        log.debug("Result variablePercentage={}, chance={}, roll={}", variablePercentage, chance, roll);
        return roll.compareTo(chance) < 0;
    }
}
