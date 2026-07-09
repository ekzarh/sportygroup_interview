package com.sportygroup.jackpot.processor.service;

import com.sportygroup.jackpot.common.model.event.BetEvent;

public interface JackpotProcessorService {
    void processBetEvent(BetEvent betEvent);
}
