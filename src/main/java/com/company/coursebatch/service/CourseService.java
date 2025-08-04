package com.company.coursebatch.service;

import com.company.coursebatch.dto.ApiResponseDto;
import com.company.coursebatch.dto.CourseApiDto;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for retrieving course data
 * Implementations can be real API clients or mock services based on profile
 */
public interface CourseService {

    /**
     * Fetch all courses with pagination support
     * @return List of all courses
     */
    List<CourseApiDto> fetchAllCourses();

    /**
     * Fetch courses for a specific page
     * @param page Page number (1-based)
     * @param size Number of items per page
     * @return API response with courses and pagination info
     */
    ApiResponseDto fetchCoursesPage(int page, int size);

    /**
     * Fetch courses filtered by date range
     * @param startDate Start date for filtering
     * @param endDate End date for filtering
     * @return List of courses within the date range
     */
    List<CourseApiDto> fetchCoursesByDateRange(LocalDate startDate, LocalDate endDate);

    /**
     * Test connectivity to the data source
     * @return true if connection is successful
     */
    boolean testConnection();

    /**
     * Get the service type/name for identification
     * @return Service identifier (e.g., "API", "MOCK")
     */
    String getServiceType();
}