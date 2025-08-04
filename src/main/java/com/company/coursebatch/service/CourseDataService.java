package com.company.coursebatch.service;

import com.company.coursebatch.dto.ApiResponseDto;
import com.company.coursebatch.dto.CourseApiDto;
import com.company.coursebatch.dto.PaginationDto;
import com.company.coursebatch.mapper.CourseMapper;
import com.company.coursebatch.model.Course;
import com.company.coursebatch.repository.CourseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for reading course data from the database
 * This is used by controllers to serve data to clients
 * The data is populated by batch jobs from external APIs
 */
@Service
public class CourseDataService {

    private static final Logger logger = LoggerFactory.getLogger(CourseDataService.class);

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseMapper courseMapper;

    /**
     * Get all courses from database
     */
    public List<CourseApiDto> getAllCourses() {
        logger.debug("Fetching all courses from database");
        
        List<Course> courses = courseRepository.findAll(Sort.by(Sort.Direction.ASC, "startDate"));
        List<CourseApiDto> courseDtos = courseMapper.toDtoList(courses);
        
        logger.info("Retrieved {} courses from database", courseDtos.size());
        return courseDtos;
    }

    /**
     * Get courses with pagination
     */
    public ApiResponseDto getCoursesPage(int page, int size) {
        logger.debug("Fetching courses page {} with size {}", page, size);
        
        // Create pageable request (0-based for Spring Data)
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("startDate").ascending());
        Page<Course> coursePage = courseRepository.findAll(pageable);
        
        // Convert to DTOs
        List<CourseApiDto> courseDtos = coursePage.getContent().stream()
                .map(courseMapper::toDto)
                .collect(Collectors.toList());
        
        // Create pagination info
        PaginationDto pagination = new PaginationDto(
                page,
                size,
                coursePage.getTotalElements(),
                coursePage.getTotalPages(),
                coursePage.hasNext()
        );
        
        logger.info("Retrieved page {} with {} courses (total: {})", 
                page, courseDtos.size(), coursePage.getTotalElements());
        
        return new ApiResponseDto(courseDtos, pagination);
    }

    /**
     * Get courses by date range
     */
    public List<CourseApiDto> getCoursesByDateRange(LocalDate startDate, LocalDate endDate) {
        logger.debug("Fetching courses for date range: {} to {}", startDate, endDate);
        
        List<Course> courses = courseRepository.findCoursesByDateRange(startDate, endDate);
        List<CourseApiDto> courseDtos = courseMapper.toDtoList(courses);
        
        logger.info("Retrieved {} courses for date range", courseDtos.size());
        return courseDtos;
    }

    /**
     * Get active courses (currently running)
     */
    public List<CourseApiDto> getActiveCourses() {
        logger.debug("Fetching active courses");
        
        LocalDate today = LocalDate.now();
        List<Course> courses = courseRepository.findActiveCourses(today);
        List<CourseApiDto> courseDtos = courseMapper.toDtoList(courses);
        
        logger.info("Retrieved {} active courses", courseDtos.size());
        return courseDtos;
    }

    /**
     * Get courses by title keyword
     */
    public List<CourseApiDto> getCoursesByTitle(String keyword) {
        logger.debug("Searching courses by title keyword: {}", keyword);
        
        List<Course> courses = courseRepository.findByTitleContainingIgnoreCase(keyword);
        List<CourseApiDto> courseDtos = courseMapper.toDtoList(courses);
        
        logger.info("Found {} courses matching keyword '{}'", courseDtos.size(), keyword);
        return courseDtos;
    }

    /**
     * Get courses starting after a specific date
     */
    public List<CourseApiDto> getUpcomingCourses() {
        logger.debug("Fetching upcoming courses");
        
        LocalDate today = LocalDate.now();
        List<Course> courses = courseRepository.findByStartDateAfter(today);
        List<CourseApiDto> courseDtos = courseMapper.toDtoList(courses);
        
        logger.info("Retrieved {} upcoming courses", courseDtos.size());
        return courseDtos;
    }

    /**
     * Get total count of courses in database
     */
    public long getTotalCourseCount() {
        long count = courseRepository.count();
        logger.debug("Total courses in database: {}", count);
        return count;
    }

    /**
     * Get database statistics
     */
    public String getDatabaseStatistics() {
        long totalCourses = courseRepository.count();
        LocalDate today = LocalDate.now();
        
        long activeCourses = courseRepository.findActiveCourses(today).size();
        long upcomingCourses = courseRepository.findByStartDateAfter(today).size();
        
        return String.format("Database: %d total courses (%d active, %d upcoming)", 
                totalCourses, activeCourses, upcomingCourses);
    }

    /**
     * Check if database has any courses
     */
    public boolean hasCourses() {
        return courseRepository.count() > 0;
    }
}