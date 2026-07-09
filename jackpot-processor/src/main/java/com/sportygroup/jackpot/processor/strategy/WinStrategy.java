package com.sportygroup.jackpot.processor.strategy;

import com.sportygroup.jackpot.processor.model.entity.JackpotEntity;

public interface WinStrategy {
    boolean isWinningBet(JackpotEntity jackpotEntity);
}
