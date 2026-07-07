package com.sportygroup.jackpot.api.controller;

import com.sportygroup.jackpot.api.model.SampleDto;
import com.sportygroup.jackpot.api.service.SampleService;
import com.sportygroup.jackpot.processor.model.SampleEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class SampleControllerTest {

    private SampleController sampleController;
    @Mock
    private KafkaTemplate<String, SampleEvent> sampleProducer;
    @Mock
    private SampleService sampleService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        sampleController = new SampleController(sampleProducer, sampleService);
    }
    @Test
    void createSample() {
        SampleDto sampleDto = SampleDto.builder()
                .id(111000L)
                .name("test111")
                .build();
        SampleEvent sampleEvent = SampleEvent.builder()
                .id(111000L)
                .name("test111")
                .build();
        sampleController.createSample(sampleDto);

        verify(sampleProducer, times(1)).sendDefault(String.valueOf(sampleEvent.getId()), sampleEvent);
    }

    @Test
    void getBySampleId() {
    }
}