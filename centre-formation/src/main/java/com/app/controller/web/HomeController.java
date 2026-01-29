package com.app.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    
    @GetMapping({"", "/", "/home"})
    public String home() {
        return "home"; // Create templates/home.html
    }
    
    @GetMapping("/login")
    public String login() {
        return "auth/login"; // Your existing login page
    }
    
    @GetMapping("/access-denied")
    public String accessDenied() {
        return "auth/access-denied"; // Create this if needed
    }
}