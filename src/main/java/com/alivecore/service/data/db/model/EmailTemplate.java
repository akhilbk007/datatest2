package com.alivecore.service.data.db.model;

import javax.persistence.*;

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

    public EmailTemplate() {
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

    @Override
    public String toString() {
        return "EmailTemplate{" +
            "id=" + id +
            ", code='" + code + '\'' +
            ", template='" + template + '\'' +
            ", isActive='" + isActive + '\'' +
            '}';
    }

}
