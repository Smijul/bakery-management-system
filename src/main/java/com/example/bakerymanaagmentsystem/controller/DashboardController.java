package com.example.bakerymanaagmentsystem.controller;

import com.example.bakerymanaagmentsystem.dto.DashboardSummaryDTO;
import com.example.bakerymanaagmentsystem.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "http://localhost:5173")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService){
        this.dashboardService=dashboardService;
    }

    @GetMapping("/test")
    public String dashboardTest(){
        System.out.println("Backend dashboard endpoint hit!");
        return "Hello from the Spring Boot Backend!";
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryDTO> getSummary(){
        System.out.println("Backend /summary endpoint hit!");
        return ResponseEntity.ok(dashboardService.getSummary());
    }

}
