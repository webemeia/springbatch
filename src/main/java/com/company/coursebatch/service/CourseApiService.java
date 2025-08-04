package com.company.coursebatch.service;

import com.company.coursebatch.config.ApiConfig;
import com.company.coursebatch.dto.ApiResponseDto;
import com.company.coursebatch.dto.CourseApiDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Profile("prod")
public class CourseApiService implements CourseService {

    private static final Logger logger = LoggerFactory.getLogger(CourseApiService.class);

    private final RestTemplate restTemplate;
    private final ApiConfig apiConfig;

    @Autowired
    public CourseApiService(RestTemplate restTemplate, ApiConfig apiConfig) {
        this.restTemplate = restTemplate;
        this.apiConfig = apiConfig;
    }

    /**
     * Fetch all courses with pagination support
     */
    public List<CourseApiDto> fetchAllCourses() {
        logger.info("Starting to fetch all courses from API");
        List<CourseApiDto> allCourses = new ArrayList<>();
        int currentPage = 1;
        boolean hasMoreData = true;

        while (hasMoreData) {
            try {
                ApiResponseDto response = fetchCoursesPage(currentPage, 100);
                
                if (response != null && response.getData() != null) {
                    allCourses.addAll(response.getData());
                    logger.debug("Fetched page {} with {} courses", currentPage, response.getData().size());
                    
                    // Check if there are more pages
                    hasMoreData = response.getPagination() != null && response.getPagination().isHasNext();
                    currentPage++;
                } else {
                    hasMoreData = false;
                }
                
                // Rate limiting - respect API limits
                if (hasMoreData) {
                    Thread.sleep(100); // Small delay between requests
                }
                
            } catch (Exception e) {
                logger.error("Error fetching courses at page {}: {}", currentPage, e.getMessage());
                hasMoreData = false;
            }
        }

        logger.info("Successfully fetched {} total courses", allCourses.size());
        return allCourses;
    }

    /**
     * Fetch courses for a specific page
     */
    @Retryable(
            value = {ResourceAccessException.class, HttpServerErrorException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public ApiResponseDto fetchCoursesPage(int page, int size) {
        logger.debug("Fetching courses page {} with size {}", page, size);
        
        try {
            URI uri = UriComponentsBuilder.fromHttpUrl(apiConfig.getFullUrl())
                    .queryParam("page", page)
                    .queryParam("size", size)
                    .build()
                    .toUri();

            logger.debug("Making API request to: {}", uri);
            
            ResponseEntity<ApiResponseDto> response = restTemplate.getForEntity(uri, ApiResponseDto.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                logger.debug("Successfully fetched page {} with status {}", page, response.getStatusCode());
                return response.getBody();
            } else {
                logger.warn("Unexpected response status: {} for page {}", response.getStatusCode(), page);
                return null;
            }
            
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                logger.warn("Rate limit exceeded, waiting before retry...");
                try {
                    Thread.sleep(apiConfig.getRateLimitDelay());
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                throw e; // Will trigger retry
            } else {
                logger.error("Client error fetching page {}: {} - {}", page, e.getStatusCode(), e.getMessage());
                return createEmptyResponse();
            }
        } catch (HttpServerErrorException e) {
            logger.error("Server error fetching page {}: {} - {}", page, e.getStatusCode(), e.getMessage());
            throw e; // Will trigger retry
        } catch (ResourceAccessException e) {
            logger.error("Network error fetching page {}: {}", page, e.getMessage());
            throw e; // Will trigger retry
        } catch (Exception e) {
            logger.error("Unexpected error fetching page {}: {}", page, e.getMessage(), e);
            return createEmptyResponse();
        }
    }

    /**
     * Fetch courses filtered by date range
     */
    public List<CourseApiDto> fetchCoursesByDateRange(LocalDate startDate, LocalDate endDate) {
        logger.info("Fetching courses for date range: {} to {}", startDate, endDate);
        
        try {
            URI uri = UriComponentsBuilder.fromHttpUrl(apiConfig.getFullUrl())
                    .queryParam("startDate", startDate.toString())
                    .queryParam("endDate", endDate.toString())
                    .queryParam("page", 1)
                    .queryParam("size", 1000) // Large size for filtered results
                    .build()
                    .toUri();

            ResponseEntity<ApiResponseDto> response = restTemplate.getForEntity(uri, ApiResponseDto.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                List<CourseApiDto> courses = response.getBody().getData();
                logger.info("Successfully fetched {} courses for date range", courses.size());
                return courses != null ? courses : Collections.emptyList();
            }
            
        } catch (Exception e) {
            logger.error("Error fetching courses by date range: {}", e.getMessage(), e);
        }
        
        return Collections.emptyList();
    }

    /**
     * Test API connectivity
     */
    public boolean testConnection() {
        try {
            logger.info("Testing API connection...");
            ApiResponseDto response = fetchCoursesPage(1, 1);
            boolean isConnected = response != null;
            logger.info("API connection test result: {}", isConnected ? "SUCCESS" : "FAILED");
            return isConnected;
        } catch (Exception e) {
            logger.error("API connection test failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Create empty response for error scenarios
     */
    private ApiResponseDto createEmptyResponse() {
        ApiResponseDto emptyResponse = new ApiResponseDto();
        emptyResponse.setData(Collections.emptyList());
        return emptyResponse;
    }

    @Override
    public String getServiceType() {
        return "API";
    }
}