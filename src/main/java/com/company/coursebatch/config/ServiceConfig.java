package com.company.coursebatch.config;

import com.company.coursebatch.service.CourseService;
import com.company.coursebatch.service.CourseServiceMock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;

import java.util.Arrays;

/**
 * Configuration class to log which service implementation is being used
 */
@Configuration
@Order(1) // Run first to initialize services
public class ServiceConfig implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(ServiceConfig.class);

    @Autowired
    private Environment environment;

    @Autowired
    private CourseService courseService;

    @Override
    public void run(String... args) throws Exception {
        String[] activeProfiles = environment.getActiveProfiles();
        logger.info("🏃 Application started with profiles: {}", Arrays.toString(activeProfiles));
        logger.info("📊 Using {} service for course data retrieval", courseService.getServiceType());
        
        if (courseService instanceof CourseServiceMock) {
            CourseServiceMock mockService = (CourseServiceMock) courseService;
            logger.info("🎭 {}", mockService.getMockDataStatistics());
        }
        
        // Test connection
        boolean connected = courseService.testConnection();
        logger.info("🔗 Service connection test: {}", connected ? "✅ SUCCESS" : "❌ FAILED");
    }
}