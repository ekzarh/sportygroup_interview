package com.sportygroup.jackpot.processor.model.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.Accessors;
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
    @Column(name="id")
    private Long betId;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "jackpot_id")
    private JackpotEntity jackpot;

    //not used in any logic - skipped entity creation
    @Column
    private Long userId;

    @Column
    private BigDecimal rewardAmount;

    @CreationTimestamp
    @Column
    private Instant createdAt;
}
