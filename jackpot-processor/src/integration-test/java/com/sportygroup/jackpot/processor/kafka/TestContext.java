package com.sportygroup.jackpot.processor.kafka;

import com.sportygroup.jackpot.processor.model.BetEvent;
import com.sportygroup.jackpot.processor.model.SampleEvent;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.retry.annotation.EnableRetry;

import java.time.*;
import java.util.HashMap;
import java.util.Map;

import static com.sportygroup.jackpot.processor.configuration.AppConfiguration.BETS_TOPIC;
import static com.sportygroup.jackpot.processor.configuration.AppConfiguration.SAMPLE_TOPIC;
import static java.lang.Boolean.TRUE;
import static java.time.Month.JULY;
import static org.apache.kafka.clients.CommonClientConfigs.RETRIES_CONFIG;
import static org.apache.kafka.clients.CommonClientConfigs.RETRY_BACKOFF_MS_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.ALLOW_AUTO_CREATE_TOPICS_CONFIG;
import static org.apache.kafka.clients.producer.ProducerConfig.*;

@TestConfiguration
@EnableRetry
public class TestContext {

    @Value("${kafka.bootstrap-server}")
    private String bootstrapServer;

    @Bean
    public Clock clock() {
        ZonedDateTime zonedDateTime = ZonedDateTime.of(
                LocalDate.of(2020, JULY, 17),
                LocalTime.of(23, 23, 23),
                ZoneId.of("UTC"));
        return Clock.fixed(zonedDateTime.toInstant(), ZoneId.of("UTC"));
    }

    @Bean
    public KafkaTemplate<String, SampleEvent> testSampleProducerKafkaTemplate(EmbeddedKafkaBroker embeddedKafka) {
        Map<String, Object> producerProps = KafkaTestUtils.producerProps(embeddedKafka);
        producerProps.putAll(properties());
        KafkaTemplate<String, SampleEvent> template = new KafkaTemplate<>(getSampleEventProducerFactory(embeddedKafka));
        template.setDefaultTopic(SAMPLE_TOPIC);
        return template;
    }

    @Bean
    public KafkaTemplate<String, BetEvent> testBetEventProducerKafkaTemplate(EmbeddedKafkaBroker embeddedKafka) {
        ProducerFactory<String, BetEvent> pf = getBetEventProducerFactory(embeddedKafka);
        KafkaTemplate<String, BetEvent> template = new KafkaTemplate<>(pf);
        template.setDefaultTopic(BETS_TOPIC);
        return template;
    }

    @Bean
    public DefaultKafkaProducerFactory<String, SampleEvent> getSampleEventProducerFactory(EmbeddedKafkaBroker embeddedKafka) {
        Map<String, Object> producerProps = KafkaTestUtils.producerProps(embeddedKafka);
        producerProps.putAll(properties());
        return new DefaultKafkaProducerFactory<>(producerProps, new StringSerializer(), new JsonSerializer<>());
    }

    @Bean
    public DefaultKafkaProducerFactory<String, BetEvent> getBetEventProducerFactory(EmbeddedKafkaBroker embeddedKafka) {
        Map<String, Object> producerProps = KafkaTestUtils.producerProps(embeddedKafka);
        producerProps.putAll(properties());
        return new DefaultKafkaProducerFactory<>(producerProps, new StringSerializer(), new JsonSerializer<>());
    }

    private Map<String, Object> properties() {
        return new HashMap<>() {
            {
                put(BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
                put(ACKS_CONFIG, "all");
                put(RETRIES_CONFIG, "10");
                put(RETRY_BACKOFF_MS_CONFIG, "100");
                put(MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, "1");
                put(ALLOW_AUTO_CREATE_TOPICS_CONFIG, TRUE);
            }
        };
    }

}
