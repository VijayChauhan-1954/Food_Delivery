package com.Project.Food_Delivery.controller;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
public class HealthController {
    @GetMapping("/api/health")
    Map<String,String> health() {
        return Map.of("application", "Project.Food_Delivery", "status", "UP");
    }
}