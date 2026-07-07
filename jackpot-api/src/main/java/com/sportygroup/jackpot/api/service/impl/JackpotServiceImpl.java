package com.sportygroup.jackpot.api.service.impl;

import com.sportygroup.jackpot.api.model.BetRecord;
import com.sportygroup.jackpot.api.model.JackpotRewardRecord;
import com.sportygroup.jackpot.api.model.entity.JackpotRewardEntity;
import com.sportygroup.jackpot.api.repository.JackpotRewardRepository;
import com.sportygroup.jackpot.api.service.JackpotService;
import com.sportygroup.jackpot.processor.model.BetEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;
import static java.math.BigDecimal.ZERO;

@Service
@RequiredArgsConstructor
public class JackpotServiceImpl implements JackpotService {

    private final JackpotRewardRepository repository;
    private final KafkaTemplate<String, BetEvent> jackpotBetsProducer;

    @Override
    public void placeBet(BetRecord betRecord) {
        BetEvent event = BetEvent.builder()
                .betId(betRecord.betId())
                .userId(betRecord.userId())
                .jackpotId(betRecord.jackpotId())
                .betAmount(betRecord.betAmount())
                .build();
        jackpotBetsProducer.sendDefault(String.valueOf(event.getJackpotId()), event);
    }

    @Override
    public JackpotRewardRecord findJackpotReward(Long betId) {
        Optional<JackpotRewardEntity> rewardEntity = repository.findById(betId);
        return rewardEntity
                .map(e -> new JackpotRewardRecord(TRUE, e.getUserId(), e.getJackpot().getJackpotId(), e.getRewardAmount()))
                .orElseGet(() -> new JackpotRewardRecord(FALSE, null, null, ZERO));
    }
}
