package com.company.coursebatch.controller;

import com.company.coursebatch.dto.ApiResponseDto;
import com.company.coursebatch.dto.CourseApiDto;
import com.company.coursebatch.service.CourseDataService;
import com.company.coursebatch.service.CourseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private static final Logger logger = LoggerFactory.getLogger(CourseController.class);

    @Autowired
    private CourseService courseService; // Used only for service info

    @Autowired
    private CourseDataService courseDataService; // Used for actual data from database

    /**
     * Get service information
     */
    @GetMapping("/service-info")
    public ResponseEntity<Map<String, Object>> getServiceInfo() {
        logger.info("Received request for service information");
        
        Map<String, Object> info = new HashMap<>();
        info.put("batchServiceType", courseService.getServiceType());
        info.put("batchServiceConnected", courseService.testConnection());
        info.put("databaseStatistics", courseDataService.getDatabaseStatistics());
        info.put("hasCourses", courseDataService.hasCourses());
        
        return ResponseEntity.ok(info);
    }

    /**
     * Get all courses from database
     */
    @GetMapping
    public ResponseEntity<List<CourseApiDto>> getAllCourses() {
        logger.info("Received request for all courses from database");
        
        try {
            List<CourseApiDto> courses = courseDataService.getAllCourses();
            logger.info("Retrieved {} courses from database", courses.size());
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            logger.error("Error retrieving courses from database: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get courses with pagination from database
     */
    @GetMapping("/page")
    public ResponseEntity<ApiResponseDto> getCoursesPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        logger.info("Received request for courses page {} with size {} from database", page, size);
        
        try {
            ApiResponseDto response = courseDataService.getCoursesPage(page, size);
            logger.info("Retrieved page {} with {} courses from database", page, 
                response.getData() != null ? response.getData().size() : 0);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving courses page from database: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get courses by date range from database
     */
    @GetMapping("/date-range")
    public ResponseEntity<List<CourseApiDto>> getCoursesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        logger.info("Received request for courses in date range: {} to {} from database", startDate, endDate);
        
        try {
            List<CourseApiDto> courses = courseDataService.getCoursesByDateRange(startDate, endDate);
            logger.info("Retrieved {} courses for date range from database", courses.size());
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            logger.error("Error retrieving courses by date range from database: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get active courses (currently running) from database
     */
    @GetMapping("/active")
    public ResponseEntity<List<CourseApiDto>> getActiveCourses() {
        logger.info("Received request for active courses from database");
        
        try {
            List<CourseApiDto> courses = courseDataService.getActiveCourses();
            logger.info("Retrieved {} active courses from database", courses.size());
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            logger.error("Error retrieving active courses from database: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get upcoming courses from database
     */
    @GetMapping("/upcoming")
    public ResponseEntity<List<CourseApiDto>> getUpcomingCourses() {
        logger.info("Received request for upcoming courses from database");
        
        try {
            List<CourseApiDto> courses = courseDataService.getUpcomingCourses();
            logger.info("Retrieved {} upcoming courses from database", courses.size());
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            logger.error("Error retrieving upcoming courses from database: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Search courses by title keyword from database
     */
    @GetMapping("/search")
    public ResponseEntity<List<CourseApiDto>> searchCoursesByTitle(@RequestParam String keyword) {
        logger.info("Received request to search courses by keyword: '{}'", keyword);
        
        try {
            List<CourseApiDto> courses = courseDataService.getCoursesByTitle(keyword);
            logger.info("Found {} courses matching keyword '{}' in database", courses.size(), keyword);
            return ResponseEntity.ok(courses);
        } catch (Exception e) {
            logger.error("Error searching courses by title: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Quick test endpoint to verify database service is working
     */
    @GetMapping("/quick-test")
    public ResponseEntity<Map<String, Object>> quickTest() {
        logger.info("Received request for quick database test");
        
        Map<String, Object> result = new HashMap<>();
        result.put("batchServiceType", courseService.getServiceType());
        result.put("batchServiceClass", courseService.getClass().getSimpleName());
        
        try {
            List<CourseApiDto> courses = courseDataService.getAllCourses();
            result.put("databaseCourseCount", courses.size());
            result.put("firstCourseInDb", courses.isEmpty() ? null : courses.get(0).getTitle());
            result.put("hasCourses", courseDataService.hasCourses());
            result.put("status", "SUCCESS");
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error in quick database test: {}", e.getMessage());
            result.put("error", e.getMessage());
            result.put("status", "ERROR");
            return ResponseEntity.internalServerError().body(result);
        }
    }

    /**
     * Test service connection
     */
    @GetMapping("/test-connection")
    public ResponseEntity<Map<String, Object>> testConnection() {
        logger.info("Received request to test service connection");
        
        Map<String, Object> result = new HashMap<>();
        result.put("serviceType", courseService.getServiceType());
        
        try {
            boolean connected = courseService.testConnection();
            result.put("connected", connected);
            result.put("status", connected ? "SUCCESS" : "FAILED");
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("Error testing connection: {}", e.getMessage());
            result.put("connected", false);
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }
}