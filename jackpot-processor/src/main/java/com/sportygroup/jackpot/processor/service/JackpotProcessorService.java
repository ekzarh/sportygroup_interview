package com.sportygroup.jackpot.processor.service;

import com.sportygroup.jackpot.processor.model.BetEvent;

public interface JackpotProcessorService {
    void processBetEvent(BetEvent betEvent);
}
