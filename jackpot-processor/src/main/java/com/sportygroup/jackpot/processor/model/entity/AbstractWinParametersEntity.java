package com.sportygroup.jackpot.processor.model.entity;

import com.sportygroup.jackpot.processor.model.JackpotContributionStrategyType;
import com.sportygroup.jackpot.processor.model.JackpotWinStrategyType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public class AbstractWinParametersEntity {
    @Id
    private int id;

    @OneToOne
    @JoinColumn(name = "jackpot_id")
    private JackpotEntity jackpotEntity;

    @Column(name="strategy_type")
    @Enumerated(EnumType.STRING)
    private JackpotWinStrategyType winStrategyType;
}
