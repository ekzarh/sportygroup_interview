package com.sportygroup.jackpot.api.configuration;

import com.sportygroup.jackpot.processor.model.BetEvent;
import com.sportygroup.jackpot.processor.model.SampleEvent;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

import static java.lang.Boolean.TRUE;
import static org.apache.kafka.clients.CommonClientConfigs.RETRIES_CONFIG;
import static org.apache.kafka.clients.CommonClientConfigs.RETRY_BACKOFF_MS_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.ALLOW_AUTO_CREATE_TOPICS_CONFIG;
import static org.apache.kafka.clients.producer.ProducerConfig.*;

@Configuration
@EnableKafka
@Setter
@Slf4j
@EnableJpaRepositories(basePackages = {"com.sportygroup.jackpot.api.repository"})
public class AppConfiguration {

    public static final String SAMPLE_TOPIC = "sample-topic";
    public static final String BETS_TOPIC = "jackpot-bets";
    private final String bootstrapServer;

    public AppConfiguration(@Value("${kafka.bootstrap-server}") String bootstrapServer) {
        this.bootstrapServer = bootstrapServer;
    }

    @Bean
    public KafkaTemplate<String, SampleEvent> sampleProducerKafkaTemplate() {
        Map<String, Object> properties = properties();
        ProducerFactory<String, SampleEvent> producerFactory = new DefaultKafkaProducerFactory<>(properties);
        KafkaTemplate<String, SampleEvent> template = new KafkaTemplate<>(producerFactory);
        template.setDefaultTopic(SAMPLE_TOPIC);
        return template;
    }

    @Bean
    public KafkaTemplate<String, BetEvent> jackpotBetsKafkaTemplate() {
        Map<String, Object> properties = properties();
        ProducerFactory<String, BetEvent> producerFactory = new DefaultKafkaProducerFactory<>(properties);
        KafkaTemplate<String, BetEvent> template = new KafkaTemplate<>(producerFactory);
        template.setDefaultTopic(BETS_TOPIC);
        return template;
    }

    private Map<String, Object> properties() {
        return new HashMap<>() {
            {
                put(KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
                put(VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class.getName());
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
