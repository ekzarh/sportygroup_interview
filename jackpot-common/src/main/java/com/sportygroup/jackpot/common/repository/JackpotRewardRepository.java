package com.sportygroup.jackpot.common.repository;

import com.sportygroup.jackpot.common.model.entity.JackpotRewardEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JackpotRewardRepository extends CrudRepository<JackpotRewardEntity, Long> {

}
