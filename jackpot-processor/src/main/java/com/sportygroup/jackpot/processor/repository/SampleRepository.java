package com.sportygroup.jackpot.processor.repository;

import com.sportygroup.jackpot.processor.model.entity.SampleEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SampleRepository extends CrudRepository<SampleEntity, Long> {

}
