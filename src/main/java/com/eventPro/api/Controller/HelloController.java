package com.eventPro.api.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class HelloController {

    @GetMapping
    public String hello(){
        return "Welcome to event pro app" ;
    }

    @GetMapping("/api/v1/check-in")
    public String checkIn(){
        return "check in" ;
    }
}
