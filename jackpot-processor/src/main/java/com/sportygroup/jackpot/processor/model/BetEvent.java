package com.sportygroup.jackpot.processor.model;

import lombok.*;

import java.math.BigDecimal;

@AllArgsConstructor
@ToString
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@EqualsAndHashCode
public class BetEvent {
    private Long betId;
    private Long userId;
    private Long jackpotId;
    private BigDecimal betAmount;
}
