package com.pro.Spring_Security.controller;

import com.pro.Spring_Security.model.User;
import com.pro.Spring_Security.service.JwtService;
import com.pro.Spring_Security.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    @Autowired
    private UserService service;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @PostMapping("register")
    public User register(@RequestBody User user){
        return service.saveUser(user);
    }

    @PostMapping("login")
    public String login(@RequestBody User user){
        Authentication auth =authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(),user.getPassword()));

        if(auth.isAuthenticated())
            return jwtService.generateToken(user.getUsername());
        else
            return "Login failed";
    }
}

//AuthenticationManager: This is a specialized tool provided by Spring Security.
//Its only job is to answer the question: "Are these credentials correct?"

//UserService: The "HR Department" that knows how to save user details into the database.
//AuthenticationManager: The "Security Chief" who validates passwords.
//JwtService: The "Badge Printer" that creates the JWT token strings.

//The Goal: The user sends their username and password, and wants a Token back.

//authenticationManager.authenticate(...): This is the scary part. We wrap the
//username and password into a standard token object and hand it to the authenticationManager.

//Behind the Scenes: The Manager checks the database, hashes the password, and
//compares it. If the password is wrong, this line will actually crash (throw an exception)
//or return a failed status, stopping everything.