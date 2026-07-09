package com.sportygroup.jackpot.processor.model.entity;

import com.sportygroup.jackpot.processor.model.JackpotContributionStrategyType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public class AbstractContributionParametersEntity {
    @Id
    private int id;

    @ToString.Exclude
    @OneToOne
    @JoinColumn(name = "jackpot_id")
    private JackpotEntity jackpotEntity;

    @Column(name = "strategy_type")
    @Enumerated(EnumType.STRING)
    private JackpotContributionStrategyType contributionStrategyType;
}
