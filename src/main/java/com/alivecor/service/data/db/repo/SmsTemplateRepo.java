package com.alivecor.service.data.db.repo;

import com.alivecor.service.data.db.model.SmsTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SmsTemplateRepo extends JpaRepository<SmsTemplate, String> {

    @Override
    List<SmsTemplate> findAll();

    SmsTemplate findById(Long id);

    SmsTemplate findByCode(String code);
}
