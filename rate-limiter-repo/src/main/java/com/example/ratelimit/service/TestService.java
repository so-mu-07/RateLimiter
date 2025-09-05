package com.example.ratelimit.service;

import org.springframework.stereotype.Service;

@Service
public class TestService {

    /**
     * Returns a simple weather message for the given city.
     *
     * @param city the city name
     * @return weather description
     */
    public String getWeather(String city) {
        // For demo purposes, returns a static message
        return "Weather is Hot in " + city;
    }
}
