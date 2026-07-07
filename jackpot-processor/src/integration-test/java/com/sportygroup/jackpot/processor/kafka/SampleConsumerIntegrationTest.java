package com.sportygroup.jackpot.processor.kafka;

import com.sportygroup.jackpot.processor.model.SampleEvent;
import com.sportygroup.jackpot.processor.model.entity.SampleEntity;
import com.sportygroup.jackpot.processor.repository.SampleRepository;
import jakarta.persistence.FlushModeType;
import org.awaitility.core.ConditionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static com.sportygroup.jackpot.processor.configuration.AppConfiguration.BETS_TOPIC;
import static com.sportygroup.jackpot.processor.configuration.AppConfiguration.SAMPLE_TOPIC;
import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static org.awaitility.Awaitility.with;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(classes = TestContext.class,
        properties = {"spring.main.allow-bean-definition-overriding=true"})
@ActiveProfiles("test")
@EmbeddedKafka(
        brokerProperties = "log.dir=build/${random.uuid}/embedded-kafka",
        partitions = 1,
        topics = {BETS_TOPIC, SAMPLE_TOPIC})
@SpringJUnitConfig
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class SampleConsumerIntegrationTest {

    @Autowired
    private KafkaTemplate<String, SampleEvent> testSampleRequestProducer;

    @Autowired
    private SampleRepository sampleRepository;

    // @Test
    public void happyPath() {
        SampleEvent request = new SampleEvent(111000L, "test111000");
        testSampleRequestProducer.sendDefault(String.valueOf(request.getId()), request);
        ConditionFactory conditionFactory = with()
                .atMost(30000, MILLISECONDS)
                .pollInterval(500, MILLISECONDS);
        conditionFactory.await().until(() ->  sampleRepository.existsById(request.getId()));

        SampleEntity dbResult = sampleRepository.findById(request.getId()).orElseThrow();

        assertEquals(request.getName(), dbResult.getName());
    }
}
