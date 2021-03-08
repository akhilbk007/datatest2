package com.alivecor.service.data.db.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users", uniqueConstraints = {@UniqueConstraint(columnNames = "email")})
public class User {

    public User(Object o, String email, String encode, Role user) {

    }

    public enum Role {USER, ADMIN, USER_MANAGER}

    @Id
    @GeneratedValue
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
    @NotEmpty
    private boolean isActive;

    private String mobileNo;

    private String apiKey;


    @NotEmpty
    private Long createdAt;



    public User(@NotEmpty @Email String email, String password, @NotNull Role role, @NotEmpty boolean isActive,
                String mobileNo, String apiKey, @NotEmpty Long createdAt) {
        this.email = email;
        this.password = password;
        this.role = role;
        this.isActive = isActive;
        this.mobileNo = mobileNo;
        this.apiKey = apiKey;
        this.createdAt = createdAt;
    }
}



