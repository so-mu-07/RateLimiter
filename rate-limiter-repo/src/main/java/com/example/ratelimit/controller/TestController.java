package com.example.ratelimit.controller;

import com.example.ratelimit.service.TestService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    private final TestService testService;

    // Constructor injection is the preferred way in Spring
    public TestController(TestService testService) {
        this.testService = testService;
    }

    /**
     * Simple test endpoint to verify the application is running
     *
     * @return greeting message
     */
    @GetMapping("/api/hello")
    public String hello() {
        return "hello";
    }

    /**
     * Returns weather information for a hardcoded city ("London")
     *
     * @return weather description
     */
    @GetMapping("/api/weather")
    public String getWeather() {
        return testService.getWeather("london");
    }
}
