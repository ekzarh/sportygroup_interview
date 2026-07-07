package com.sportygroup.jackpot.api.model;

import lombok.*;

@AllArgsConstructor
@ToString
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@EqualsAndHashCode
public class SampleDto {
    private Long id;
    private String name;
}
