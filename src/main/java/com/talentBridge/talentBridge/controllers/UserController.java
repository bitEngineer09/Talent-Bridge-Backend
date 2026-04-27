package com.talentBridge.talentBridge.controllers;

import com.talentBridge.talentBridge.entity.User;
import com.talentBridge.talentBridge.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController // return json response
@RequestMapping("/api/users") // base api path
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/user-dashboard")
    public String userDashboard() {
        return "User access granted";
    }

}
