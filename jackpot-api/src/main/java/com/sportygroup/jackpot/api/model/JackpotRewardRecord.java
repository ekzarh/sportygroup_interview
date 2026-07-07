package com.sportygroup.jackpot.api.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;

import java.math.BigDecimal;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public record JackpotRewardRecord (Boolean isWin, Long userId, Long jackpotId, BigDecimal rewardAmount) {}
