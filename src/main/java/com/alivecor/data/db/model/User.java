package com.alivecor.data.db.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@Entity
@AllArgsConstructor
//@NoArgsConstructor
@Table(name = "users", uniqueConstraints = {@UniqueConstraint(columnNames = "email")})
public class User {

    public enum Role {USER, ADMIN, USER_MANAGER}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotEmpty
    @Email
    private String email;
    @JsonIgnore
    @ToString.Exclude
    private String password;
    @NotNull
    @Enumerated(EnumType.STRING)
    private Role role;

    private boolean isActive;

    private String mobileNo;

    private String apiKey;

    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    public User() {
    }

    public User(@NotEmpty @Email String email, String password, @NotNull Role role, boolean isActive, String mobileNo,
                String apiKey, Date createdAt) {
        this.email = email;
        this.password = password;
        this.role = role;
        this.isActive = isActive;
        this.mobileNo = mobileNo;
        this.apiKey = apiKey;
        this.createdAt = createdAt;
    }


}



