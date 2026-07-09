package com.sportygroup.jackpot.processor.service;

import java.math.BigDecimal;

public interface RandomService {
    // decided to make current solution support up to 1 in a million bet win chance
    BigDecimal MILLION = BigDecimal.valueOf(1000000L);

    BigDecimal getRandom(long bound);
}
