package com.company.coursebatch.batch;

import com.company.coursebatch.model.Course;
import com.company.coursebatch.repository.CourseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class CourseItemWriter implements ItemWriter<Course> {

    private static final Logger logger = LoggerFactory.getLogger(CourseItemWriter.class);

    private final CourseRepository courseRepository;

    @Autowired
    public CourseItemWriter(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional
    public void write(Chunk<? extends Course> chunk) throws Exception {
        List<? extends Course> courses = chunk.getItems();
        
        if (courses == null || courses.isEmpty()) {
            logger.debug("No courses to write");
            return;
        }

        logger.debug("Writing {} courses to database", courses.size());

        List<Course> coursesToSave = new ArrayList<>();
        List<Course> coursesToUpdate = new ArrayList<>();
        int skippedCount = 0;

        // Separate new courses from existing ones for UPSERT logic
        for (Course course : courses) {
            try {
                Optional<Course> existingCourse = courseRepository.findById(course.getId());
                
                if (existingCourse.isPresent()) {
                    // Update existing course
                    Course existing = existingCourse.get();
                    updateExistingCourse(existing, course);
                    coursesToUpdate.add(existing);
                    logger.debug("Prepared course {} for update", course.getId());
                } else {
                    // New course
                    coursesToSave.add(course);
                    logger.debug("Prepared course {} for insert", course.getId());
                }
                
            } catch (Exception e) {
                logger.error("Error preparing course {} for write: {}", course.getId(), e.getMessage());
                skippedCount++;
            }
        }

        // Perform batch operations
        int insertedCount = 0;
        int updatedCount = 0;

        try {
            // Save new courses
            if (!coursesToSave.isEmpty()) {
                List<Course> savedCourses = courseRepository.saveAll(coursesToSave);
                insertedCount = savedCourses.size();
                logger.debug("Successfully inserted {} new courses", insertedCount);
            }

            // Update existing courses
            if (!coursesToUpdate.isEmpty()) {
                List<Course> updatedCourses = courseRepository.saveAll(coursesToUpdate);
                updatedCount = updatedCourses.size();
                logger.debug("Successfully updated {} existing courses", updatedCount);
            }

            logger.info("Batch write completed: {} inserted, {} updated, {} skipped", 
                insertedCount, updatedCount, skippedCount);

        } catch (DataIntegrityViolationException e) {
            logger.error("Data integrity violation during batch write: {}", e.getMessage());
            // Try to save courses individually to identify problematic records
            handleDataIntegrityViolation(courses);
        } catch (Exception e) {
            logger.error("Unexpected error during batch write: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Update existing course with new data
     */
    private void updateExistingCourse(Course existing, Course newData) {
        // Update fields only if they are different
        if (!existing.getTitle().equals(newData.getTitle())) {
            existing.setTitle(newData.getTitle());
        }
        
        if ((existing.getDescription() == null && newData.getDescription() != null) ||
            (existing.getDescription() != null && !existing.getDescription().equals(newData.getDescription()))) {
            existing.setDescription(newData.getDescription());
        }
        
        if (!existing.getStartDate().equals(newData.getStartDate())) {
            existing.setStartDate(newData.getStartDate());
        }
        
        if (!existing.getEndDate().equals(newData.getEndDate())) {
            existing.setEndDate(newData.getEndDate());
        }
        
        // updatedAt will be set automatically by the @UpdateTimestamp annotation
    }

    /**
     * Handle data integrity violations by processing courses individually
     */
    private void handleDataIntegrityViolation(List<? extends Course> courses) {
        logger.warn("Handling data integrity violation by processing courses individually");
        
        int successCount = 0;
        int failureCount = 0;
        
        for (Course course : courses) {
            try {
                Optional<Course> existingCourse = courseRepository.findById(course.getId());
                
                if (existingCourse.isPresent()) {
                    Course existing = existingCourse.get();
                    updateExistingCourse(existing, course);
                    courseRepository.save(existing);
                } else {
                    courseRepository.save(course);
                }
                
                successCount++;
                logger.debug("Successfully saved course {} individually", course.getId());
                
            } catch (Exception e) {
                failureCount++;
                logger.error("Failed to save course {} individually: {}", course.getId(), e.getMessage());
            }
        }
        
        logger.info("Individual processing completed: {} successful, {} failed", successCount, failureCount);
    }

    /**
     * Validate course before writing
     */
    private boolean isValidForWrite(Course course) {
        if (course.getId() == null) {
            logger.warn("Course ID is null, cannot write to database");
            return false;
        }
        
        if (course.getTitle() == null || course.getTitle().trim().isEmpty()) {
            logger.warn("Course {} has null or empty title", course.getId());
            return false;
        }
        
        if (course.getStartDate() == null || course.getEndDate() == null) {
            logger.warn("Course {} has null dates", course.getId());
            return false;
        }
        
        if (!course.getStartDate().isBefore(course.getEndDate())) {
            logger.warn("Course {} has invalid date range", course.getId());
            return false;
        }
        
        return true;
    }
}