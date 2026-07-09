package com.sportygroup.jackpot.processor.configuration;

import com.sportygroup.jackpot.common.model.event.BetEvent;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableKafka
@Setter
@Slf4j
@ComponentScan(basePackages = {"com.sportygroup.jackpot.common.repository", "com.sportygroup.jackpot.processor.repository"})
@EnableJpaRepositories(basePackages = {"com.sportygroup.jackpot.common.repository", "com.sportygroup.jackpot.processor.repository"})
@EntityScan(basePackages = {"com.sportygroup.jackpot.common.model", "com.sportygroup.jackpot.processor.model"})
@EnableTransactionManagement
@EnableAutoConfiguration
public class AppConfiguration {

    public static final String BETS_TOPIC = "jackpot-bets";
    private final String bootstrapServer;

    public AppConfiguration(@Value("${kafka.bootstrap-server}") String bootstrapServer) {
        this.bootstrapServer = bootstrapServer;
    }

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public ConsumerFactory<String, BetEvent> consumerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        props.put(JsonDeserializer.VALUE_DEFAULT_TYPE, BetEvent.class.getName());
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);

        return new DefaultKafkaConsumerFactory<>(props);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, BetEvent> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, BetEvent> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL_IMMEDIATE);
        return factory;
    }
}
