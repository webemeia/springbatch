package com.company.coursebatch.batch;

import com.company.coursebatch.dto.CourseApiDto;
import com.company.coursebatch.mapper.CourseMapper;
import com.company.coursebatch.model.Course;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Set;

@Component
public class CourseItemProcessor implements ItemProcessor<CourseApiDto, Course> {

    private static final Logger logger = LoggerFactory.getLogger(CourseItemProcessor.class);

    private final CourseMapper courseMapper;
    private final Validator validator;

    @Autowired
    public CourseItemProcessor(CourseMapper courseMapper, Validator validator) {
        this.courseMapper = courseMapper;
        this.validator = validator;
    }

    @Override
    public Course process(CourseApiDto item) throws Exception {
        if (item == null) {
            logger.warn("Received null CourseApiDto, skipping");
            return null;
        }

        logger.debug("Processing course: {}", item.getId());

        try {
            // Basic validation checks
            if (!isValidCourseData(item)) {
                logger.warn("Course {} failed basic validation, skipping", item.getId());
                return null;
            }

            // Convert DTO to Entity
            Course course = courseMapper.toEntity(item);

            // Apply business rules and transformations
            course = applyBusinessRules(course);

            // Validate the entity using Bean Validation
            Set<ConstraintViolation<Course>> violations = validator.validate(course);
            if (!violations.isEmpty()) {
                logger.warn("Course {} failed validation: {}", course.getId(), 
                    violations.iterator().next().getMessage());
                return null;
            }

            logger.debug("Successfully processed course: {}", course.getId());
            return course;

        } catch (Exception e) {
            logger.error("Error processing course {}: {}", item.getId(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Perform basic validation on the CourseApiDto
     */
    private boolean isValidCourseData(CourseApiDto dto) {
        // Check required fields
        if (dto.getId() == null) {
            logger.warn("Course ID is null");
            return false;
        }

        if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
            logger.warn("Course {} has null or empty title", dto.getId());
            return false;
        }

        if (dto.getStartDate() == null) {
            logger.warn("Course {} has null start date", dto.getId());
            return false;
        }

        if (dto.getEndDate() == null) {
            logger.warn("Course {} has null end date", dto.getId());
            return false;
        }

        // Validate date range
        if (!dto.getStartDate().isBefore(dto.getEndDate())) {
            logger.warn("Course {} has invalid date range: {} to {}", 
                dto.getId(), dto.getStartDate(), dto.getEndDate());
            return false;
        }

        // Check if dates are reasonable (not too far in the past or future)
        LocalDate now = LocalDate.now();
        LocalDate maxPastDate = now.minusYears(5);
        LocalDate maxFutureDate = now.plusYears(5);

        if (dto.getEndDate().isBefore(maxPastDate)) {
            logger.warn("Course {} end date is too far in the past: {}", dto.getId(), dto.getEndDate());
            return false;
        }

        if (dto.getStartDate().isAfter(maxFutureDate)) {
            logger.warn("Course {} start date is too far in the future: {}", dto.getId(), dto.getStartDate());
            return false;
        }

        return true;
    }

    /**
     * Apply business rules and transformations to the Course entity
     */
    private Course applyBusinessRules(Course course) {
        // Sanitize title - remove extra whitespace and limit length
        if (course.getTitle() != null) {
            String sanitizedTitle = course.getTitle().trim().replaceAll("\\s+", " ");
            if (sanitizedTitle.length() > 255) {
                sanitizedTitle = sanitizedTitle.substring(0, 255);
                logger.debug("Truncated title for course {}", course.getId());
            }
            course.setTitle(sanitizedTitle);
        }

        // Sanitize description - remove extra whitespace
        if (course.getDescription() != null && !course.getDescription().trim().isEmpty()) {
            String sanitizedDescription = course.getDescription().trim().replaceAll("\\s+", " ");
            // Limit description length to reasonable size (5000 characters)
            if (sanitizedDescription.length() > 5000) {
                sanitizedDescription = sanitizedDescription.substring(0, 5000);
                logger.debug("Truncated description for course {}", course.getId());
            }
            course.setDescription(sanitizedDescription);
        } else {
            // Set empty description to null
            course.setDescription(null);
        }

        return course;
    }

    /**
     * Check if a course should be skipped based on business logic
     */
    private boolean shouldSkipCourse(Course course) {
        // Skip courses that ended more than 2 years ago
        LocalDate twoYearsAgo = LocalDate.now().minusYears(2);
        if (course.getEndDate().isBefore(twoYearsAgo)) {
            logger.debug("Skipping old course {} that ended on {}", course.getId(), course.getEndDate());
            return true;
        }

        // Skip courses with suspicious titles (could be test data)
        String title = course.getTitle().toLowerCase();
        if (title.contains("test") || title.contains("demo") || title.contains("sample")) {
            logger.debug("Skipping test/demo course: {}", course.getId());
            return true;
        }

        return false;
    }
}