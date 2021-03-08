package com.alivecor.service.api.controller;

import com.alivecor.service.data.dto.ApiKeyDto;
import com.alivecor.service.data.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/login")
public class LoginApi {

    private static final Logger logger = LoggerFactory.getLogger(LoginApi.class);

    @Autowired
    private AuthService authService;

    @PostMapping(value = "/token")
    @CrossOrigin
    public ApiKeyDto login(@RequestParam("username") String userName,
                           @RequestParam("password") String password) {

        logger.info("Entered parameters username : {} and password : {}", userName, password);
        return authService.getApiKey(userName, password);
    }


}