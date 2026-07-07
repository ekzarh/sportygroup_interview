package com.sportygroup.jackpot.processor.model.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
@Table(name = "t_jackpot")
public class JackpotEntity {
    @Id
    @Column(name="id")
    private Long jackpotId;

    @Column
    private BigDecimal initialPool;

    @Column
    private BigDecimal currentPool;

    @OneToOne(mappedBy="jackpotEntity")
    private AbstractContributionParametersEntity contributionParameters;

    @OneToOne(mappedBy="jackpotEntity")
    private AbstractWinParametersEntity winParameters;
}
