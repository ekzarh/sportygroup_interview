package com.sportygroup.jackpot.processor.repository;

import com.sportygroup.jackpot.processor.model.entity.JackpotRewardEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JackpotRewardRepository extends CrudRepository<JackpotRewardEntity, Long> {

}
