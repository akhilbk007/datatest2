package com.alivecor.data.dto;

public class LoginDto {

    private String username;

    private String password;

    public LoginDto() {
    }

    public LoginDto(String userName, String password) {
        this.username = userName;
        this.password = password;
    }

    public String getUserName() {
        return username;
    }

    public void setUserName(String userName) {
        this.username = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "LoginDto{" +
            "userName='" + username + '\'' +
            ", password='" + password + '\'' +
            '}';
    }
}


