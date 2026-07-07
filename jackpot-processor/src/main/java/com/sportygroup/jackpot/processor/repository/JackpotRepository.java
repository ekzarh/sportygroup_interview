package com.sportygroup.jackpot.processor.repository;

import com.sportygroup.jackpot.processor.model.entity.JackpotEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JackpotRepository extends CrudRepository<JackpotEntity, Long> {

}
