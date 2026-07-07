package com.sportygroup.jackpot.processor.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Entity
@Table(name = "t_jackpot_contribution")
public class JackpotContributionEntity {
    @Id
    @Column(name="id")
    private Long betId;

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
