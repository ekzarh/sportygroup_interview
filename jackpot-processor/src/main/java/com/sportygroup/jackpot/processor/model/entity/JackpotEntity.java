package com.sportygroup.jackpot.processor.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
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
}
