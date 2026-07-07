package com.sportygroup.jackpot.api.controller;

import com.sportygroup.jackpot.processor.model.BetEvent;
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

import java.util.Map;
import java.util.UUID;

import static com.sportygroup.jackpot.api.configuration.AppConfiguration.BETS_TOPIC;

@TestConfiguration
public class TestContext {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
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
