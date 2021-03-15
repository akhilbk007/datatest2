package com.alivecor.data.service;

import com.alivecor.data.db.model.User;
import com.alivecor.data.db.repo.UserRepository;
import com.alivecor.data.dto.ApiKeyDto;
import com.alivecor.remoteclient.GetClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Clock;

@Service
public class AuthService {
    Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private GetClient getClient;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @Autowired
    private Clock clock;

    public ApiKeyDto getApiKey(String userName, String password) {
        logger.info("auth service getApiKey method called with params user : {}, and pwd : {}", userName, password);
        try {
            ApiKeyDto apiKey = getClient.postAuth(userName, password);
            logger.info("in auth service apikey : {},{}", apiKey, apiKey.getApiKey());

            /*
            Store Api key in database table corresponding to a email
             */
            if (apiKey != null && apiKey.getApiKey() != null) {
                Boolean isExist = userRepository.existsByEmail(userName);
                if (!isExist) {
                    User user = new User();
                    user.setEmail(userName);
                    user.setPassword(passwordEncoder.encode(apiKey.getApiKey()));
                    user.setRole(User.Role.USER);
                    user.setActive(true);
                    user.setMobileNo("8527809821");
                    user.setApiKey(apiKey.getApiKey());
                    user.setCreatedAt(clock.millis());
                    userRepository.save(user);
                }
            }
            return apiKey;
        } catch (Throwable exception) {
            logger.error("Auth service getapikey exception", exception);
        }
        return null;
    }
}