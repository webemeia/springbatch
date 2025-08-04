package com.company.coursebatch.controller;

import com.company.coursebatch.service.CourseDataService;
import com.company.coursebatch.service.CourseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private static final Logger logger = LoggerFactory.getLogger(HealthController.class);

    @Autowired
    private CourseService courseService;

    @Autowired
    private CourseDataService courseDataService;

    /**
     * Comprehensive health check showing batch service and database status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getHealthStatus() {
        logger.info("Health check requested");
        
        Map<String, Object> health = new HashMap<>();
        
        try {
            // Batch service health
            Map<String, Object> batchService = new HashMap<>();
            batchService.put("type", courseService.getServiceType());
            batchService.put("class", courseService.getClass().getSimpleName());
            batchService.put("connected", courseService.testConnection());
            health.put("batchService", batchService);
            
            // Database health
            Map<String, Object> database = new HashMap<>();
            long courseCount = courseDataService.getTotalCourseCount();
            database.put("courseCount", courseCount);
            database.put("hasCourses", courseCount > 0);
            database.put("statistics", courseDataService.getDatabaseStatistics());
            health.put("database", database);
            
            // Overall status
            boolean isHealthy = (boolean) batchService.get("connected") && courseCount >= 0;
            health.put("status", isHealthy ? "UP" : "DOWN");
            health.put("timestamp", System.currentTimeMillis());
            
            logger.info("Health check completed: {}", health.get("status"));
            return ResponseEntity.ok(health);
            
        } catch (Exception e) {
            logger.error("Health check failed: {}", e.getMessage());
            
            Map<String, Object> errorHealth = new HashMap<>();
            errorHealth.put("status", "DOWN");
            errorHealth.put("error", e.getMessage());
            errorHealth.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.internalServerError().body(errorHealth);
        }
    }

    /**
     * Test the batch service directly (for debugging)
     */
    @GetMapping("/test-batch-service")
    public ResponseEntity<Map<String, Object>> testBatchService() {
        logger.info("Testing batch service directly");
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            result.put("serviceType", courseService.getServiceType());
            result.put("serviceClass", courseService.getClass().getSimpleName());
            result.put("connectionTest", courseService.testConnection());
            
            // Test fetching data
            var courses = courseService.fetchAllCourses();
            result.put("coursesFetched", courses.size());
            result.put("firstCourse", courses.isEmpty() ? null : courses.get(0).getTitle());
            
            result.put("status", "SUCCESS");
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            logger.error("Error testing batch service: {}", e.getMessage(), e);
            result.put("error", e.getMessage());
            result.put("status", "ERROR");
            return ResponseEntity.internalServerError().body(result);
        }
    }
}