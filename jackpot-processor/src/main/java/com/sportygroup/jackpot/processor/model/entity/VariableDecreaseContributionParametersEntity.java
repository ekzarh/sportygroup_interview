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
@Table(name = "t_variable_decrease_contribution_parameters")
public class VariableDecreaseContributionParametersEntity extends AbstractContributionParametersEntity{

    @Column
    private BigDecimal startPercentage;

    @Column
    private BigDecimal decreaseStep;

    @Column
    private BigDecimal stepAmount;

    @Column
    private BigDecimal minPercentage;

}
