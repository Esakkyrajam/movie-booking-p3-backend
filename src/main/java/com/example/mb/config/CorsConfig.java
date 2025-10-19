// src/main/java/com/example/mb/config/CorsConfig.java
package com.example.mb.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // Apply CORS to all paths (e.g., /register, /login, /bookings)
                .allowedOrigins("https://moviebookingp3.netlify.app") // <-- 🎯 CRITICAL: Your React application's URL
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Allow all common HTTP methods
                .allowedHeaders("*") // Allow all headers (like Content-Type, Authorization, etc.)
                .allowCredentials(true); // Important for session cookies or HTTP authentication
    }
}