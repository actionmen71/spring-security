package com.example.Pong.controller;


import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

//@Controller       doesn't work
@RestController
public class GreetingController {

    @GetMapping("/hello")
    public String Greet(){
        return  "hello";
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/user")
    public String GreetUser(){
        return  "hello, user";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public String GreetAdmin(){
        return  "hello, Admin";
    }


}
