package com.sportygroup.jackpot.api.controller;

import com.sportygroup.jackpot.api.model.JackpotRewardRecord;
import com.sportygroup.jackpot.api.service.JackpotService;
import com.sportygroup.jackpot.common.model.BetRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping(JackpotController.BETS_ENDPOINT)
public class JackpotController {

    public static final String BETS_ENDPOINT = "/bets";

    private final JackpotService jackpotService;

    @PostMapping
    public ResponseEntity<String> postBet(@RequestBody BetRecord bet) {
        log.info("Received bet={}", bet);
        jackpotService.placeBet(bet);
        log.info("Successfully placed bet={}", bet);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/{betId}")
    public ResponseEntity<JackpotRewardRecord> findJackpotReward(@PathVariable("betId") long betId) {
        log.info("Searching jackpot rewards by betId={}", betId);
        JackpotRewardRecord result = jackpotService.findJackpotReward(betId);
        log.info("Successfully found result={}", result);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
