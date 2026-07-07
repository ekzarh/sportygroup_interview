package com.sportygroup.jackpot.processor.model.entity;

import com.sportygroup.jackpot.processor.model.JackpotContributionStrategyType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.Accessors;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public class AbstractContributionParametersEntity {
    @Id
    private int id;

    @OneToOne
    @JoinColumn(name = "jackpot_id")
    private JackpotEntity jackpotEntity;

    @Column(name="strategy_type")
    @Enumerated(EnumType.STRING)
    private JackpotContributionStrategyType contributionStrategyType;
}
