package com.alivecor.data.db.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "email_template")
public class EmailTemplate {
    @Id
    @GeneratedValue
    private Long id;

    @Column(name = "code")
    private String code;

    @Column(name = "template")
    private String template;

    @Column(name = "is_active")
    private String isActive;

    private String subject;

    public EmailTemplate() {
    }

    public EmailTemplate(Long id, String code, String template, String isActive,
                         String subject) {
        this.id = id;
        this.code = code;
        this.template = template;
        this.isActive = isActive;
        this.subject = subject;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTemplate() {
        return template;
    }

    public void setTemplate(String template) {
        this.template = template;
    }

    public String getIsActive() {
        return isActive;
    }

    public void setIsActive(String isActive) {
        this.isActive = isActive;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    @Override
    public String toString() {
        return "EmailTemplate{" +
            "id=" + id +
            ", code='" + code + '\'' +
            ", template='" + template + '\'' +
            ", isActive='" + isActive + '\'' +
            ", subject='" + subject + '\'' +
            '}';
    }
}
