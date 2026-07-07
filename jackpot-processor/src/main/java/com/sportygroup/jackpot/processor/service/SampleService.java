package com.sportygroup.jackpot.processor.service;

import com.sportygroup.jackpot.processor.model.SampleEvent;

import java.util.Optional;

public interface SampleService {
    Optional<SampleEvent> getSample(Long id);
    void saveSample(SampleEvent sample);

}
