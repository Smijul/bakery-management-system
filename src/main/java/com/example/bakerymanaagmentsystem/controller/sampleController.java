package com.example.bakerymanaagmentsystem.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class sampleController {

    @GetMapping("/samplesecuritychceck")
    public String getRequest(HttpServletRequest request){
        return "Hello" +request.getSession().getId();
    }
}
