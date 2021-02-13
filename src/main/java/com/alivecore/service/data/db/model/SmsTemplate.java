package com.alivecore.service.data.db.model;

import javax.persistence.*;

@Entity
@Table(name = "sms_template")
public class SmsTemplate {
    @Id
    @GeneratedValue
    private Long id;

    @Column(name = "code")
    private String code;

    @Column(name = "template")
    private String template;

    @Column(name = "is_active")
    private String isActive;

    @Column(name = "template_id")
    private String templateId;

    @Override
    public String toString() {
        return "SmsTemplate{" +
            "id=" + id +
            ", code='" + code + '\'' +
            ", template='" + template + '\'' +
            ", isActive='" + isActive + '\'' +
            ", templateId='" + templateId + '\'' +
            '}';
    }

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public SmsTemplate() {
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

}
