package com.sportygroup.jackpot.common.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
@Table(name = "t_jackpot_reward")
public class JackpotRewardEntity {
    @Id
    @Column(name = "id")
    private Long betId;

    @Column(insertable = false, updatable = false)
    private Long jackpotId;

    //not used in any logic - skipped entity creation
    @Column
    private Long userId;

    @Column
    private BigDecimal rewardAmount;

    @CreationTimestamp
    @Column
    private Instant createdAt;
}
