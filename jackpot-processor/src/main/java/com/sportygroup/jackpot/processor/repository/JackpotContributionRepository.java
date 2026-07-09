package com.sportygroup.jackpot.processor.repository;

import com.sportygroup.jackpot.processor.model.entity.JackpotContributionEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JackpotContributionRepository extends CrudRepository<JackpotContributionEntity, Long> {

}
