package com.sportygroup.jackpot.processor.kafka;

import com.sportygroup.jackpot.processor.model.SampleEvent;
import com.sportygroup.jackpot.processor.model.entity.SampleEntity;
import com.sportygroup.jackpot.processor.service.SampleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import static com.sportygroup.jackpot.processor.configuration.AppConfiguration.SAMPLE_TOPIC;

@Service
@RequiredArgsConstructor
@Slf4j
public class SampleProcessor  {

    private final SampleService sampleService;

    @KafkaListener(topics = SAMPLE_TOPIC, groupId = "sampleGroup", autoStartup="true")
    public void listen(ConsumerRecord<String, SampleEvent> record) {
        log.info("Received record={}", record);
        SampleEvent value = record.value();
        SampleEntity entity = SampleEntity.builder()
                .id(value.getId())
                .name(value.getName())
                .build();
        sampleService.saveSample(value);
        log.info("Successfully saved record={}", value);
    }
}
