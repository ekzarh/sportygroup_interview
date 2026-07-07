package com.sportygroup.jackpot.processor.model.entity;

import com.sportygroup.jackpot.processor.model.JackpotContributionStrategyType;
import com.sportygroup.jackpot.processor.model.JackpotWinStrategyType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.Accessors;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public class AbstractWinParametersEntity {
    @Id
    private int id;

    @ToString.Exclude
    @OneToOne
    @JoinColumn(name = "jackpot_id")
    private JackpotEntity jackpotEntity;

    @Column(name="strategy_type")
    @Enumerated(EnumType.STRING)
    private JackpotWinStrategyType winStrategyType;
}
