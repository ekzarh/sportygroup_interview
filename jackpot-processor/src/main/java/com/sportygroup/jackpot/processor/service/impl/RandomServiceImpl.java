package com.sportygroup.jackpot.processor.service.impl;

import com.sportygroup.jackpot.processor.service.RandomService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.UUID;

@Service
public class RandomServiceImpl implements RandomService {
    @Override
    public BigDecimal getRandom(long bound) {
        SecureRandom random = new SecureRandom(UUID.randomUUID().toString().getBytes());
        return BigDecimal.valueOf(random.nextLong(MILLION.longValue()));
    }
}
