package com.alivecor.service.data.service;

import com.alivecor.service.data.dto.ApiKeyDto;
import com.alivecor.service.remoteclient.GetClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private GetClient getClient;

    public ApiKeyDto getApiKey(String userName, String password) {
        logger.info("auth service getApiKey method called with params user : {}, and pwd : {}", userName, password);
        try {
            ApiKeyDto apiKey = getClient.postAuth(userName, password);
            logger.info("in auth service apikey : {}", apiKey.getApiKey());
            /*
            Store Api key in database table corresponding to a email
             */
            return apiKey;

        } catch (Throwable exception) {
            logger.error("Auth service getapikey exception", exception);
        }

        return null;
    }
}