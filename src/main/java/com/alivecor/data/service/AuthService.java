package com.alivecor.data.service;

import com.alivecor.data.db.model.Practice;
import com.alivecor.data.db.model.User;
import com.alivecor.data.db.repo.PracticeRepo;
import com.alivecor.data.db.repo.UserRepository;
import com.alivecor.data.dto.ApiKeyDto;
import com.alivecor.data.dto.TeamDto;
import com.alivecor.remoteclient.GetClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;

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
    private PracticeRepo practiceRepo;

    public ApiKeyDto getApiKey(String userName, String password) {
        try {
            /*
            Get API Key from Kardia Pro using entered credentials
             */
            ApiKeyDto apiKey = getClient.postAuth(userName, password);

            if (apiKey != null && apiKey.getApiKey() != null) {
                TeamDto teamDto = getClient.getTeam(apiKey.getApiKey());

                /*
                Get details of team with which the user is associated
                 */
                if (teamDto != null && teamDto.getTeamID() != null) {
                    logger.info("User belongs to team ----> {}", teamDto.toString());

                    /*
                    Check if User belongs to any Medanta Practice
                     */
                    Practice practice = practiceRepo.findByTeamId(teamDto.getTeamID());
                    if (practice != null) {
                        Boolean isExist = userRepository.existsByEmail(userName);
                        /*
                        Store user details in database table corresponding to entered email if not already stored
                         */
                        if (!isExist) {
                            User user = new User();
                            user.setEmail(userName);
                            user.setPassword(passwordEncoder.encode(apiKey.getApiKey()));
                            user.setRole(User.Role.USER);
                            user.setActive(true);
                            user.setApiKey(apiKey.getApiKey());
                            user.setCreatedAt(new Date());
                            user.setPractice(practice);
                            userRepository.save(user);
                        }
                        return apiKey;
                    } else {
                        logger.error("User doesn't belong to any Medanta Practice");
                        return null;
                    }
                } else {
                    logger.error("Can't find the details of teams with which the user is associated");
                    return null;
                }
            }
            return apiKey;
        } catch (Throwable exception) {
            logger.error("Auth service getapikey exception", exception);
        }
        return null;
    }
}