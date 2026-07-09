package com.sportygroup.jackpot.processor.service.impl;

import com.sportygroup.jackpot.processor.service.RandomService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;

@Service
public class RandomServiceImpl implements RandomService {
    @Override
    public BigDecimal getRandom(long bound) {
        SecureRandom random = new SecureRandom();
        return BigDecimal.valueOf(random.nextLong(MILLION.longValue()));
    }
}
