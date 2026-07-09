package com.sportygroup.jackpot.processor.kafka;

import com.sportygroup.jackpot.common.model.event.BetEvent;
import com.sportygroup.jackpot.processor.service.JackpotProcessorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.time.Duration;

import static com.sportygroup.jackpot.processor.configuration.AppConfiguration.BETS_TOPIC;

@Service
@RequiredArgsConstructor
@Slf4j
public class JackpotBetsProcessor {

    private final JackpotProcessorService jackpotProcessorService;

    @KafkaListener(topics = BETS_TOPIC, groupId = "betProcessorGroup", autoStartup = "true")
    public void listen(ConsumerRecord<String, BetEvent> record, Acknowledgment ack) {
        BetEvent betEvent = record.value();
        log.info("Received bet event partition={}, offset={}, payload={}", record.partition(), record.offset(), betEvent);

        try {
            jackpotProcessorService.processBetEvent(betEvent);
            ack.acknowledge();
            log.info("Successfully processed bet event partition={}, offset={}", record.partition(), record.offset());
        } catch (RuntimeException exception) {
            //skipped error handling implementation due to time constraints. See README.md ErrorHandling the real solution proposed approach.
            log.error("Error processing record partition={}, offset={}, exception={}", record.partition(), record.offset(), exception.getMessage(), exception);
            ack.nack(Duration.ZERO);
        }
    }
}
