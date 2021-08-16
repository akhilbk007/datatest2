package com.alivecor.data.service;

import com.alivecor.data.db.model.Practice;
import com.alivecor.data.db.model.User;
import com.alivecor.data.db.repo.UserRepository;
import com.alivecor.data.dto.response.MrnPrefixDto;
import com.alivecor.exception.AlivecorException;
import com.alivecor.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PracticeService {

    @Autowired
    private UserRepository userRepository;

    public MrnPrefixDto getPracticeMrnPrefix() {
        User user = Utils.getUser(userRepository);

        if (user != null && user.getPractice() != null) {
            Practice practice = user.getPractice();
            return new MrnPrefixDto(practice.getName(), practice.getMrnPrefix());
        } else {
            throw new AlivecorException(AlivecorException.Reason.Forbidden, "Not any practice is associated with user",
                "Not any practice is associated with user");
        }
    }
}
