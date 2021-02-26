package com.alivecor.service.data.db.repo;

import com.alivecor.service.data.db.model.EmailTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailTemplateRepo extends JpaRepository<EmailTemplate, String> {
    @Override
    List<EmailTemplate> findAll();

    EmailTemplate findById(Long Id);

    EmailTemplate findByCode(String code);

}
