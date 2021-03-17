package com.alivecor.api.controller;

import com.alivecor.data.dto.ApiKeyDto;
import com.alivecor.data.dto.LoginDto;
import com.alivecor.data.service.AuthService;
import com.alivecor.exception.AlivecorException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
@RequestMapping("/api/login")
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @Autowired
    private AuthService authService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    @CrossOrigin
    public ApiKeyDto login(@RequestBody LoginDto loginDto) {
        logger.info("Entered parameters username : {} and password : {}", loginDto.getUsername(), loginDto.getPassword());
        if (loginDto.getUsername() != null && loginDto.getPassword() != null) {
            ApiKeyDto apiKey = authService.getApiKey(loginDto.getUsername(), loginDto.getPassword());
            if (apiKey != null && apiKey.getApiKey() != null) {
                logger.info("if block executed");
                return apiKey;
            } else {
                logger.info("else block executed");
                throw new AlivecorException(AlivecorException.Reason.Unauthorized, "Invalid credentials",
                    "Invalid credentials : " + loginDto.getUsername());
            }
        } else {
            throw new AlivecorException(AlivecorException.Reason.Unauthorized, "Username and password are manadatory ",
                "Username and password are manadatory");
        }
    }
}