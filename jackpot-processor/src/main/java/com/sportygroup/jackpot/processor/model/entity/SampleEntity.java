package com.sportygroup.jackpot.processor.model.entity;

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
@Table(name = "t_sample")
public class SampleEntity {
    @Id
    // @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    private String name;
}
