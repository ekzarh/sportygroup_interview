package com.sportygroup.jackpot.api.repository;

import com.sportygroup.jackpot.api.model.entity.JackpotRewardEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JackpotRewardRepository extends CrudRepository<JackpotRewardEntity, Long> {

}
