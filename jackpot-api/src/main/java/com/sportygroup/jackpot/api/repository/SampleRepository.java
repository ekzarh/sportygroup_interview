package com.sportygroup.jackpot.api.repository;

import com.sportygroup.jackpot.api.model.entity.SampleEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SampleRepository extends CrudRepository<SampleEntity, Long> {

}
