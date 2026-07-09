package com.sportygroup.jackpot.api.controller;

import com.sportygroup.jackpot.api.model.JackpotRewardRecord;
import com.sportygroup.jackpot.common.model.BetRecord;
import com.sportygroup.jackpot.common.model.event.BetEvent;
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

import java.math.BigDecimal;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static com.sportygroup.jackpot.api.configuration.AppConfiguration.BETS_TOPIC;
import static com.sportygroup.jackpot.api.controller.JackpotController.BETS_ENDPOINT;
import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
@SpringBootTest(classes = TestContext.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"spring.main.allow-bean-definition-overriding=true"})
@ActiveProfiles("test")
@EmbeddedKafka(
        brokerProperties = "log.dir=build/${random.uuid}/embedded-kafka",
        partitions = 1,
        topics = {BETS_TOPIC})
@SpringJUnitConfig
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class JackpotControllerIntegrationTest {

    public static final int STANDARD_TIMEOUT = 90000;

    @Autowired
    private Consumer<String, BetEvent> testBetEventConsumer;
    @Autowired
    private TestRestTemplate testRestTemplate;

    @Test
    public void placeBetHappyPath() {
        BetRecord request = new BetRecord(10102000L, 10101050L, 10100000L, BigDecimal.valueOf(10025, 2));
        ResponseEntity<BetRecord> response = testRestTemplate.postForEntity(BETS_ENDPOINT, request, BetRecord.class);

        List<BetEvent> events = thenReadJackpotBetsEvents();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, events.size());
        BetEvent betEvent = events.getFirst();
        assertEquals(request.jackpotId(), betEvent.getJackpotId());
        assertEquals(request.betAmount(), betEvent.getBetAmount());
    }

    @Test
    public void findJackpotRewardHappyPath() {
        ResponseEntity<JackpotRewardRecord> response = testRestTemplate.getForEntity(BETS_ENDPOINT + "/" + "10101000", JackpotRewardRecord.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        JackpotRewardRecord jackpotRewardRecord = response.getBody();
        assertNotNull(jackpotRewardRecord);
        assertEquals(10100000L, jackpotRewardRecord.jackpotId());
        assertEquals(BigDecimal.valueOf(40020, 2), jackpotRewardRecord.rewardAmount());
        assertTrue(jackpotRewardRecord.isWin());
    }

    @Test
    public void findJackpotRewardNotFound() {
        ResponseEntity<JackpotRewardRecord> response = testRestTemplate.getForEntity(BETS_ENDPOINT + "/" + "999112200", JackpotRewardRecord.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        JackpotRewardRecord jackpotRewardRecord = response.getBody();

        assertNotNull(jackpotRewardRecord);
        assertNull(jackpotRewardRecord.jackpotId());
        assertFalse(jackpotRewardRecord.isWin());
        assertEquals(BigDecimal.ZERO, jackpotRewardRecord.rewardAmount());
    }

    protected List<BetEvent> thenReadJackpotBetsEvents() {
        ConsumerRecords<String, BetEvent> replies = KafkaTestUtils.getRecords(testBetEventConsumer, Duration.of(STANDARD_TIMEOUT, ChronoUnit.MILLIS), 1);
        List<BetEvent> betEvents = new ArrayList<>();
        Iterable<ConsumerRecord<String, BetEvent>> records = replies.records(BETS_TOPIC);
        for (ConsumerRecord<String, BetEvent> record : records) {
            BetEvent event = record.value();
            betEvents.add(event);
        }
        return betEvents;
    }
}
