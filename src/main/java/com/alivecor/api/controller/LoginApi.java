package com.alivecor.api.controller;

import com.alivecor.data.dto.ApiKeyDto;
import com.alivecor.data.dto.LoginDto;
import com.alivecor.data.service.AuthService;
import com.alivecor.exception.AlivecorException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("/api/login")
public class LoginApi {

    private static final Logger logger = LoggerFactory.getLogger(LoginApi.class);

    @Autowired
    private AuthService authService;

    @PostMapping(value = "")
    @CrossOrigin
    public ApiKeyDto login(@RequestBody LoginDto loginDto) {
        logger.info("Entered parameters username : {} and password : {}", loginDto.getUserName(), loginDto.getPassword());
        if (loginDto.getUserName() != null && loginDto.getPassword() != null) {
            ApiKeyDto apiKey = authService.getApiKey(loginDto.getUserName(), loginDto.getPassword());
            if (apiKey != null && apiKey.getApiKey() != null) {
                logger.info("if block executed");
                return apiKey;
            } else {
                logger.info("else block executed");
                throw new AlivecorException(AlivecorException.Reason.Unauthorized, "Invalid credentials",
                    "Invalid credentials : " + loginDto.getUserName());
            }
        } else {
            throw new AlivecorException(AlivecorException.Reason.Unauthorized, "Username and password are manadatory ",
                "Username and password are manadatory");
        }
    }
}