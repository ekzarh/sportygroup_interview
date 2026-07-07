package com.sportygroup.jackpot.processor.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Entity
@Table(name = "t_fixed_percentage_contribution_parameters")
public class FixedPercentageContributionParametersEntity extends AbstractContributionParametersEntity{

    @Column
    private BigDecimal fixedPercentage;

}
