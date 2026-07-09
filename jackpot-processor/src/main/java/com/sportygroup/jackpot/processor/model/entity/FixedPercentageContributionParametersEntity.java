package com.sportygroup.jackpot.processor.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;

@Getter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
@Table(name = "t_fixed_percentage_contribution_parameters")
public class FixedPercentageContributionParametersEntity extends AbstractContributionParametersEntity {

    @Column
    private BigDecimal fixedPercentage;

}
