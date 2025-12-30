package com.pro.Spring_Security.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    @GetMapping("hello")
    public String greet(HttpServletRequest request){
        return  "Hello world" + request.getAuthType() +" " + request.getSession().getId();
    }

    @GetMapping("hi")
    public String myName(HttpServletRequest request){
        return "Hi my name is ankit" + request.getAuthType() +" " + request.getRequestedSessionId();
    }
}
