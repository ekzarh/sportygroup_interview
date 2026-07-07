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
@Table(name = "t_variable_increase_win_parameters")
public class VariableIncreaseWinParametersEntity extends AbstractWinParametersEntity{

    @Column
    private BigDecimal startPercentage;

    @Column
    private BigDecimal jackpotLimit;

}
