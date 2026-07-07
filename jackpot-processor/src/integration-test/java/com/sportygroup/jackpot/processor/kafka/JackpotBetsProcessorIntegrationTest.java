package com.sportygroup.jackpot.processor.kafka;

import com.sportygroup.jackpot.processor.model.BetEvent;
import com.sportygroup.jackpot.processor.model.entity.JackpotContributionEntity;
import com.sportygroup.jackpot.processor.model.entity.JackpotEntity;
import com.sportygroup.jackpot.processor.model.entity.JackpotRewardEntity;
import com.sportygroup.jackpot.processor.repository.JackpotContributionRepository;
import com.sportygroup.jackpot.processor.repository.JackpotRepository;
import com.sportygroup.jackpot.processor.repository.JackpotRewardRepository;
import org.awaitility.core.ConditionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;
import java.util.Optional;

import static com.sportygroup.jackpot.processor.configuration.AppConfiguration.BETS_TOPIC;
import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static org.awaitility.Awaitility.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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
//@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class JackpotBetsProcessorIntegrationTest {

    @Autowired
    private KafkaTemplate<String, BetEvent> testBetEventKafkaTemplate;

    @Autowired
    private JackpotRepository jackpotRepository;

    @Autowired
    private JackpotRewardRepository jackpotRewardRepository;

    @Autowired
    private JackpotContributionRepository jackpotContributionRepository;

    @Test
    public void happyPath() {
        long betId = 20102000L;
        long jackpotId = 20100000L;
        BetEvent event = new BetEvent(betId, 20101050L, jackpotId, BigDecimal.valueOf(10000, 2));
        testBetEventKafkaTemplate.sendDefault(String.valueOf(event.getBetId()), event);
        BigDecimal currentPool = BigDecimal.valueOf(50025L, 2);
        BigDecimal expectedContribution = BigDecimal.valueOf(4500L, 2);
        BigDecimal expectedLosePool = currentPool.add(expectedContribution);
        ConditionFactory conditionFactory = with()
                .atMost(30000, MILLISECONDS)
                .pollInterval(500, MILLISECONDS);
        conditionFactory.await().until(() -> currentPool.compareTo(jackpotRepository.findById(jackpotId).orElseThrow().getCurrentPool()) != 0);

        JackpotEntity jackpotEntity = jackpotRepository.findById(jackpotId).orElseThrow();
        Optional<JackpotRewardEntity> jackpotRewardEntity = jackpotRewardRepository.findById(betId);
        JackpotContributionEntity jackpotContributionEntity = jackpotContributionRepository.findById(betId).orElseThrow();

        assertEquals(expectedLosePool, jackpotContributionEntity.getCurrentJackpotAmount());
        assertEquals(expectedContribution, jackpotContributionEntity.getContributionAmount());
        assertNotNull(jackpotContributionEntity.getCreatedAt());
        if (jackpotRewardEntity.isPresent()) {
            assertEquals(jackpotEntity.getInitialPool(), jackpotEntity.getCurrentPool());
            assertEquals(expectedLosePool, jackpotRewardEntity.get().getRewardAmount());
        } else {
            assertEquals(expectedLosePool, jackpotEntity.getCurrentPool());
        }
    }

    @Test
    public void fixedPercentageHappyPath() {
        long betId = 20112000L;
        long jackpotId = 20110000;
        BetEvent event = new BetEvent(betId, 20101050L, jackpotId, BigDecimal.valueOf(10000, 2));
        testBetEventKafkaTemplate.sendDefault(String.valueOf(event.getBetId()), event);
        BigDecimal currentPool = BigDecimal.valueOf(50030L, 2);
        BigDecimal expectedLosePool = BigDecimal.valueOf(53030L, 2);
        ConditionFactory conditionFactory = with()
                .atMost(30000, MILLISECONDS)
                .pollInterval(500, MILLISECONDS);
        conditionFactory.await().until(() -> currentPool.compareTo(jackpotRepository.findById(jackpotId).orElseThrow().getCurrentPool()) != 0);

        JackpotEntity jackpotEntity = jackpotRepository.findById(jackpotId).orElseThrow();
        Optional<JackpotRewardEntity> jackpotRewardEntity = jackpotRewardRepository.findById(betId);
        if (jackpotRewardEntity.isPresent()) {
            assertEquals(jackpotEntity.getInitialPool(), jackpotEntity.getCurrentPool());
            assertEquals(expectedLosePool, jackpotRewardEntity.get().getRewardAmount());
        } else {
            assertEquals(expectedLosePool, jackpotEntity.getCurrentPool());
        }
    }

    @Test
    public void variablePercentageHappyPath() {
        long betId = 20122000L;
        long jackpotId = 20120000;
        BetEvent event = new BetEvent(betId, 20121050L, jackpotId, BigDecimal.valueOf(10000, 2));
        testBetEventKafkaTemplate.sendDefault(String.valueOf(event.getBetId()), event);
        BigDecimal currentPool = BigDecimal.valueOf(20000L, 2);
        BigDecimal expectedLosePool = BigDecimal.valueOf(27000L, 2);
        ConditionFactory conditionFactory = with()
                .atMost(30000, MILLISECONDS)
                .pollInterval(500, MILLISECONDS);
        conditionFactory.await().until(() -> currentPool.compareTo(jackpotRepository.findById(jackpotId)
                .orElseThrow()
                .getCurrentPool()) != 0);

        JackpotEntity jackpotEntity = jackpotRepository.findById(jackpotId).orElseThrow();
        Optional<JackpotRewardEntity> jackpotRewardEntity = jackpotRewardRepository.findById(betId);
        if (jackpotRewardEntity.isPresent()) {
            assertEquals(jackpotEntity.getInitialPool(), jackpotEntity.getCurrentPool());
            assertEquals(expectedLosePool, jackpotRewardEntity.get().getRewardAmount());
        } else {
            assertEquals(expectedLosePool, jackpotEntity.getCurrentPool());
        }
    }
}
