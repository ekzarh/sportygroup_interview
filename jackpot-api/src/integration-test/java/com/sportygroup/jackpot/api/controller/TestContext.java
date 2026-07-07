package com.sportygroup.jackpot.api.controller;

import com.sportygroup.jackpot.processor.model.BetEvent;
import com.sportygroup.jackpot.processor.model.SampleEvent;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.retry.annotation.EnableRetry;

import java.time.*;
import java.util.Map;
import java.util.UUID;

import static com.sportygroup.jackpot.api.configuration.AppConfiguration.BETS_TOPIC;
import static com.sportygroup.jackpot.api.configuration.AppConfiguration.SAMPLE_TOPIC;
import static java.time.Month.JULY;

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
    public Consumer<String, SampleEvent> testSampleRequestConsumer(EmbeddedKafkaBroker embeddedKafka) {
        Map<String, Object> consumerProps =
                KafkaTestUtils.consumerProps("sample-app" + UUID.randomUUID(), "true", embeddedKafka);
        consumerProps.put(JsonDeserializer.VALUE_DEFAULT_TYPE,
                SampleEvent.class.getName());
        ConsumerFactory<String, SampleEvent> cf =
                new DefaultKafkaConsumerFactory<>(consumerProps, new StringDeserializer(), new JsonDeserializer<>());
        Consumer<String, SampleEvent> sampleEventConsumer = cf.createConsumer();
        embeddedKafka.consumeFromAnEmbeddedTopic(sampleEventConsumer, SAMPLE_TOPIC);
        return sampleEventConsumer;
    }

    @Bean
    public Consumer<String, BetEvent> testBetEventConsumer(EmbeddedKafkaBroker embeddedKafka) {
        Map<String, Object> consumerProps =
                KafkaTestUtils.consumerProps("sample-app" + UUID.randomUUID(), "true", embeddedKafka);
        consumerProps.put(JsonDeserializer.VALUE_DEFAULT_TYPE,
                BetEvent.class.getName());
        ConsumerFactory<String, BetEvent> cf =
                new DefaultKafkaConsumerFactory<>(consumerProps, new StringDeserializer(), new JsonDeserializer<>());
        Consumer<String, BetEvent> testBetEventConsumer = cf.createConsumer();
        embeddedKafka.consumeFromAnEmbeddedTopic(testBetEventConsumer, BETS_TOPIC);
        return testBetEventConsumer;
    }
}
