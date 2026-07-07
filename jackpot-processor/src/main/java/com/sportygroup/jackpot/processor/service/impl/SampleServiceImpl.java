package com.sportygroup.jackpot.processor.service.impl;

import com.sportygroup.jackpot.processor.model.SampleEvent;
import com.sportygroup.jackpot.processor.model.entity.SampleEntity;
import com.sportygroup.jackpot.processor.repository.SampleRepository;
import com.sportygroup.jackpot.processor.service.SampleService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SampleServiceImpl implements SampleService {

    private final SampleRepository repository;

    public SampleServiceImpl(SampleRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<SampleEvent> getSample(Long id) {
        Optional<SampleEntity> entity = repository.findById(id);
        return entity.map(e -> SampleEvent.builder()
                .id(e.getId())
                .name(e.getName())
                .build());
    }

    @Override
    public void saveSample(SampleEvent sample) {
        SampleEntity entity = SampleEntity.builder()
                .id(sample.getId())
                .name(sample.getName())
                .build();
        repository.save(entity);
    }
}
