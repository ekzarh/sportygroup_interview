package com.sportygroup.jackpot.api.controller;

import com.sportygroup.jackpot.api.model.SampleDto;
import com.sportygroup.jackpot.api.service.SampleService;
import com.sportygroup.jackpot.processor.model.SampleEvent;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static com.sportygroup.jackpot.api.configuration.AppConfiguration.SAMPLE_TOPIC;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(classes = TestContext.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"spring.main.allow-bean-definition-overriding=true"})
@ActiveProfiles("test")
@EmbeddedKafka(
        brokerProperties = "log.dir=build/${random.uuid}/embedded-kafka",
        partitions = 1,
        topics = {SAMPLE_TOPIC})
@SpringJUnitConfig
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class SampleControllerIntegrationTest {

    public static final int STANDARD_TIMEOUT = 90000;

    @Autowired
    private Consumer<String, SampleEvent> testSampleRequestConsumer;
    @Autowired
    private TestRestTemplate testRestTemplate;
    @Autowired
    private SampleService sampleService;

    @Test
    public void happyPath() {
        SampleDto request = new SampleDto(111000L, "test111000");
        ResponseEntity<SampleDto> response = testRestTemplate.postForEntity("/sample", request, SampleDto.class);

        List<SampleEvent> events = thenReadCreateSampleRequestResult();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, events.size());
        assertEquals(request.getName(), events.get(0).getName());
    }

    protected List<SampleEvent> thenReadCreateSampleRequestResult() {
        ConsumerRecords<String, SampleEvent> replies = KafkaTestUtils.getRecords(testSampleRequestConsumer, Duration.of(STANDARD_TIMEOUT, ChronoUnit.MILLIS), 1);
        List<SampleEvent> sampleEvents = new ArrayList<>();
        Iterable<ConsumerRecord<String, SampleEvent>> records = replies.records("sample-topic");
        for (ConsumerRecord<String, SampleEvent> record : records) {
            SampleEvent event = record.value();
            sampleEvents.add(event);
        }
        return sampleEvents;
    }
}
