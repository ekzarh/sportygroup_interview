package com.sportygroup.jackpot.processor.model;

import lombok.*;

@AllArgsConstructor
@ToString
@Getter
@Builder(toBuilder = true)
@NoArgsConstructor
@EqualsAndHashCode
public class SampleEvent {
    private Long id;
    private String name;
}
