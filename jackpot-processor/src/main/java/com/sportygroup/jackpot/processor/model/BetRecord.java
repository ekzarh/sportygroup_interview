package com.sportygroup.jackpot.processor.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;

import java.math.BigDecimal;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public record BetRecord(Long betId, Long userId, Long jackpotId, BigDecimal betAmount) {}