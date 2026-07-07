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
@Entity
@ToString
@Table(name = "t_jackpot_contribution")
public class JackpotContributionEntity {
    @Id
    @Column(name="id")
    private Long betId;

    @ToString.Exclude
    @ManyToOne
    @JoinColumn(name = "jackpot_id")
    private JackpotEntity jackpot;

    //not used in any logic - skipped entity creation
    @Column
    private Long userId;

    @Column
    private BigDecimal stakeAmount;

    @Column
    private BigDecimal contributionAmount;

    @Column
    private BigDecimal currentJackpotAmount;

    @CreationTimestamp
    @Column
    private Instant createdAt;
}
