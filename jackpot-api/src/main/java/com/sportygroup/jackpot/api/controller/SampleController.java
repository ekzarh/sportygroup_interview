package com.sportygroup.jackpot.api.controller;

import com.sportygroup.jackpot.api.model.SampleDto;
import com.sportygroup.jackpot.api.service.SampleService;
import com.sportygroup.jackpot.processor.model.SampleEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/sample")
public class SampleController {

    private final KafkaTemplate<String, SampleEvent> sampleProducer;
    private final SampleService sampleService;

    @PostMapping
    public ResponseEntity<String> createSample(@RequestBody SampleDto sample) {
        log.info("Received sampleDto={}", sample);
        sampleProducer.sendDefault(String.valueOf(sample.getId()), SampleEvent.builder()
                .id(sample.getId())
                .name(sample.getName())
                .build());
        log.info("Successfully processed sampleDto={}", sample);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<SampleDto> getBySampleId(@RequestParam("id") long id) {
        log.info("Searching sample by id={}", id);
        SampleDto sample = sampleService.getSample(id);
        log.info("Successfully found sample={}", sample);
        return new ResponseEntity<>(sample, HttpStatus.OK);


    }
}
