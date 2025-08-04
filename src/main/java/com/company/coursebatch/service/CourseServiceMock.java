package com.company.coursebatch.service;

import com.company.coursebatch.dto.ApiResponseDto;
import com.company.coursebatch.dto.CourseApiDto;
import com.company.coursebatch.dto.PaginationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@Profile({"!prod"}) // Active for all profiles except prod
public class CourseServiceMock implements CourseService {

    private static final Logger logger = LoggerFactory.getLogger(CourseServiceMock.class);
    private final List<CourseApiDto> mockCourses = new ArrayList<>();
    private final Random random = new Random();

    // Course categories and topics for realistic mock data
    private static final String[] CATEGORIES = {
        "Programming", "Data Science", "Web Development", "Mobile Development", 
        "DevOps", "Cloud Computing", "Artificial Intelligence", "Machine Learning",
        "Cybersecurity", "Database", "System Design", "Software Architecture"
    };

    private static final String[] TECHNOLOGIES = {
        "Java", "Python", "JavaScript", "React", "Angular", "Vue.js", "Node.js",
        "Spring Boot", "Django", "Flask", "Express", "Docker", "Kubernetes",
        "AWS", "Azure", "GCP", "MongoDB", "PostgreSQL", "MySQL", "Redis",
        "Microservices", "REST API", "GraphQL", "Git", "Jenkins", "CI/CD"
    };

    private static final String[] LEVELS = {
        "Beginner", "Intermediate", "Advanced", "Expert"
    };

    public CourseServiceMock() {
        logger.info("Initializing CourseServiceMock with 100 mock courses");
        generateMockCourses();
        logger.info("Mock courses initialized: {} courses available", mockCourses.size());
    }

    private void generateMockCourses() {
        LocalDate baseDate = LocalDate.now().minusMonths(6);
        
        for (int i = 1; i <= 100; i++) {
            CourseApiDto course = new CourseApiDto();
            course.setId((long) (1000 + i));
            course.setTitle(generateCourseTitle());
            course.setDescription(generateCourseDescription());
            
            // Generate random date ranges (courses can be 1-6 months long)
            LocalDate startDate = baseDate.plusDays(random.nextInt(180));
            int courseDuration = 30 + random.nextInt(150); // 1-5 months
            LocalDate endDate = startDate.plusDays(courseDuration);
            
            course.setStartDate(startDate);
            course.setEndDate(endDate);
            
            mockCourses.add(course);
        }
        
        // Sort by start date for more realistic pagination
        mockCourses.sort((c1, c2) -> c1.getStartDate().compareTo(c2.getStartDate()));
    }

    private String generateCourseTitle() {
        String level = LEVELS[random.nextInt(LEVELS.length)];
        String category = CATEGORIES[random.nextInt(CATEGORIES.length)];
        String technology = TECHNOLOGIES[random.nextInt(TECHNOLOGIES.length)];
        
        String[] patterns = {
            "%s %s with %s",
            "%s %s Development",
            "Complete %s %s Course",
            "Master %s: %s Edition",
            "%s %s Bootcamp",
            "Professional %s %s",
            "%s %s Fundamentals",
            "Advanced %s with %s"
        };
        
        String pattern = patterns[random.nextInt(patterns.length)];
        return String.format(pattern, level, category, technology)
                .replace("Beginner Advanced", "Advanced")
                .replace("Expert Fundamentals", "Expert");
    }

    private String generateCourseDescription() {
        String[] descriptions = {
            "Learn the fundamentals and build real-world projects with hands-on experience and expert guidance.",
            "Master advanced concepts through practical exercises, case studies, and industry best practices.",
            "Comprehensive course covering theory, implementation, and deployment with real-world examples.",
            "Step-by-step guide to becoming proficient with interactive labs and project-based learning.",
            "Industry-focused curriculum designed by experts with practical applications and career guidance.",
            "Complete learning path from basics to advanced topics with continuous assessment and feedback.",
            "Hands-on training with real projects, code reviews, and mentorship from industry professionals.",
            "In-depth exploration of concepts with practical implementation and performance optimization techniques.",
            "Professional-grade course with certification preparation and portfolio development opportunities.",
            "Intensive bootcamp-style learning with peer collaboration and instructor-led sessions."
        };
        
        return descriptions[random.nextInt(descriptions.length)];
    }

    @Override
    public List<CourseApiDto> fetchAllCourses() {
        logger.info("Fetching all {} mock courses", mockCourses.size());
        logger.debug("Mock courses initialized: {}", !mockCourses.isEmpty());
        
        if (mockCourses.isEmpty()) {
            logger.warn("Mock courses list is empty! Reinitializing...");
            generateMockCourses();
        }
        
        // Simulate some processing delay
        simulateNetworkDelay();
        
        logger.info("Returning {} mock courses", mockCourses.size());
        return new ArrayList<>(mockCourses);
    }

    @Override
    public ApiResponseDto fetchCoursesPage(int page, int size) {
        logger.debug("Fetching mock courses page {} with size {}", page, size);
        
        // Simulate network delay
        simulateNetworkDelay();
        
        // Calculate pagination
        int totalElements = mockCourses.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int startIndex = (page - 1) * size;
        int endIndex = Math.min(startIndex + size, totalElements);
        boolean hasNext = page < totalPages;
        
        // Get the page data
        List<CourseApiDto> pageData = new ArrayList<>();
        if (startIndex < totalElements) {
            pageData = mockCourses.subList(startIndex, endIndex);
        }
        
        // Create pagination info
        PaginationDto pagination = new PaginationDto(page, size, totalElements, totalPages, hasNext);
        
        return new ApiResponseDto(pageData, pagination);
    }

    @Override
    public List<CourseApiDto> fetchCoursesByDateRange(LocalDate startDate, LocalDate endDate) {
        logger.debug("Fetching mock courses for date range: {} to {}", startDate, endDate);
        
        // Simulate network delay
        simulateNetworkDelay();
        
        List<CourseApiDto> filteredCourses = mockCourses.stream()
                .filter(course -> {
                    LocalDate courseStart = course.getStartDate();
                    LocalDate courseEnd = course.getEndDate();
                    
                    // Course overlaps with the requested date range
                    return !(courseEnd.isBefore(startDate) || courseStart.isAfter(endDate));
                })
                .collect(Collectors.toList());
        
        logger.debug("Found {} courses in date range", filteredCourses.size());
        return filteredCourses;
    }

    @Override
    public boolean testConnection() {
        logger.debug("Testing mock service connection");
        
        // Simulate connection test
        simulateNetworkDelay();
        
        // Mock service is always "connected"
        logger.debug("Mock service connection test: SUCCESS");
        return true;
    }

    @Override
    public String getServiceType() {
        return "MOCK";
    }

    /**
     * Simulate network delay for more realistic behavior
     */
    private void simulateNetworkDelay() {
        try {
            // Random delay between 100-500ms to simulate network latency
            int delay = 100 + random.nextInt(400);
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Mock service delay interrupted", e);
        }
    }

    /**
     * Get mock courses by category for testing
     */
    public List<CourseApiDto> getCoursesByCategory(String category) {
        return mockCourses.stream()
                .filter(course -> course.getTitle().toLowerCase().contains(category.toLowerCase()))
                .collect(Collectors.toList());
    }

    /**
     * Get statistics about mock data for debugging
     */
    public String getMockDataStatistics() {
        LocalDate earliestStart = mockCourses.stream()
                .map(CourseApiDto::getStartDate)
                .min(LocalDate::compareTo)
                .orElse(LocalDate.now());
        
        LocalDate latestEnd = mockCourses.stream()
                .map(CourseApiDto::getEndDate)
                .max(LocalDate::compareTo)
                .orElse(LocalDate.now());
        
        return String.format("Mock Data: %d courses, Date range: %s to %s", 
                mockCourses.size(), earliestStart, latestEnd);
    }
}