package com.alivecor.api.controller;

import com.alivecor.exception.AlivecorException;
import com.alivecor.data.dto.ApiKeyDto;
import com.alivecor.data.service.AuthService;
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
    public ApiKeyDto login(@RequestParam("username") String userName,
                           @RequestParam("password") String password) {

        logger.info("Entered parameters username : {} and password : {}", userName, password);
        ApiKeyDto apiKey = authService.getApiKey(userName, password);
        if (apiKey != null && apiKey.getApiKey() != null) {
            logger.info("if block executed");
            return apiKey;
        } else {
            logger.info("else block executed");
            throw new AlivecorException(AlivecorException.Reason.Unauthorized, "Invalid credentials", "Invalid credentials : " + userName);
        }

    }
}