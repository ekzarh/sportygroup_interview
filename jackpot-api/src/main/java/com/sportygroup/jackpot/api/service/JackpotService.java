package com.sportygroup.jackpot.api.service;

import com.sportygroup.jackpot.api.model.JackpotRewardRecord;
import com.sportygroup.jackpot.common.model.BetRecord;

public interface JackpotService {
    void placeBet(BetRecord betRecord);

    JackpotRewardRecord findJackpotReward(Long betId);
}
