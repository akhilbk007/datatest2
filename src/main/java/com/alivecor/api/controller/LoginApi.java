package com.alivecor.api.controller;

import com.alivecor.data.dto.ApiKeyDto;
import com.alivecor.data.dto.LoginDto;
import com.alivecor.data.service.AuthService;
import com.alivecor.exception.AlivecorException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin
@RestController
@RequestMapping("/api/login")
public class LoginApi {

    private static final Logger logger = LoggerFactory.getLogger(LoginApi.class);

    @Autowired
    private AuthService authService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    @CrossOrigin
    public ApiKeyDto login(@RequestBody LoginDto loginDto) {
        if (loginDto.getUsername() != null && loginDto.getPassword() != null) {
            ApiKeyDto apiKey = authService.getApiKey(loginDto.getUsername(), loginDto.getPassword());
            if (apiKey != null && apiKey.getApiKey() != null) {
                logger.info("Valid Credentials for user ---> {}", loginDto.getUsername());
                return apiKey;
            } else {
                logger.info("Invalid Credentials for user ---> {}", loginDto.getUsername());
                throw new AlivecorException(AlivecorException.Reason.Unauthorized, "Invalid credentials",
                    "Invalid credentials : " + loginDto.getUsername());
            }
        } else {
            throw new AlivecorException(AlivecorException.Reason.Unauthorized, "Username and password are manadatory ",
                "Username and password are manadatory");
        }
    }
}