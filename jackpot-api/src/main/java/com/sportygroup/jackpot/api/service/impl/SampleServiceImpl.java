package com.sportygroup.jackpot.api.service.impl;

import com.sportygroup.jackpot.api.model.SampleDto;
import com.sportygroup.jackpot.api.model.entity.SampleEntity;
import com.sportygroup.jackpot.api.repository.SampleRepository;
import com.sportygroup.jackpot.api.service.SampleService;
import org.springframework.stereotype.Service;

@Service
public class SampleServiceImpl implements SampleService {

    private final SampleRepository repository;

    public SampleServiceImpl(SampleRepository repository) {
        this.repository = repository;
    }

    @Override
    public SampleDto getSample(Long id) {
        SampleEntity entity = repository.findById(id).orElseThrow();
        return SampleDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .build();
    }
}
