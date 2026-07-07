package com.sportygroup.jackpot.processor.service;

import java.math.BigDecimal;

public interface RandomService {

    BigDecimal getRandom(long bound);
}
