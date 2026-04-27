package com.talentBridge.talentBridge.services;

import com.talentBridge.talentBridge.entity.User;
import com.talentBridge.talentBridge.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    public UserRepository userRepository;

    // register user
    public User register(User user) {
        return userRepository.save(user);
    }
}
