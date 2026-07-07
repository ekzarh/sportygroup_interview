package com.sportygroup.jackpot.api.service;

import com.sportygroup.jackpot.api.model.BetRecord;
import com.sportygroup.jackpot.api.model.JackpotRewardRecord;

public interface JackpotService {
    void placeBet(BetRecord betRecord);
    JackpotRewardRecord findJackpotReward(Long betId);
}
