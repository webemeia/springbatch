package com.company.coursebatch.batch;

import com.company.coursebatch.dto.CourseApiDto;
import com.company.coursebatch.service.CourseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.annotation.BeforeStep;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemStream;
import org.springframework.batch.item.ItemStreamException;

import java.time.LocalDate;
import java.util.Iterator;
import java.util.List;

public class CourseItemReader implements ItemReader<CourseApiDto>, ItemStream {

    private static final Logger logger = LoggerFactory.getLogger(CourseItemReader.class);
    private static final String CURRENT_INDEX_KEY = "current.index";
    private static final String TOTAL_ITEMS_KEY = "total.items";

    private final CourseService courseService;
    private List<CourseApiDto> courseData;
    private Iterator<CourseApiDto> courseIterator;
    private int currentIndex;
    private LocalDate startDate;
    private LocalDate endDate;
    private StepExecution stepExecution;

    public CourseItemReader(CourseService courseService) {
        if (courseService == null) {
            throw new IllegalArgumentException("CourseService cannot be null");
        }
        this.courseService = courseService;
        this.currentIndex = 0;
        
        logger.info("🏗️ CourseItemReader constructed with service: {} ({})", 
            courseService.getServiceType(), courseService.getClass().getSimpleName());
    }

    @BeforeStep
    public void beforeStep(StepExecution stepExecution) {
        this.stepExecution = stepExecution;
        
        // Extract job parameters
        if (stepExecution.getJobParameters().getDate("startDate") != null) {
            this.startDate = stepExecution.getJobParameters().getDate("startDate").toInstant()
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        }
        if (stepExecution.getJobParameters().getDate("endDate") != null) {
            this.endDate = stepExecution.getJobParameters().getDate("endDate").toInstant()
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        }
        
        logger.info("CourseItemReader initialized with date range: {} to {}", startDate, endDate);
    }

    @Override
    public void open(ExecutionContext executionContext) throws ItemStreamException {
        logger.info("🔍 Opening CourseItemReader");
        logger.info("🔍 CourseService instance: {}", courseService != null ? courseService.getClass().getSimpleName() : "NULL");
        
        // Restore state if this is a restart
        if (executionContext.containsKey(CURRENT_INDEX_KEY)) {
            currentIndex = executionContext.getInt(CURRENT_INDEX_KEY);
            logger.info("Resuming from index: {}", currentIndex);
        }

        try {
            // Fetch data from service (API or Mock)
            logger.info("Using {} service for data retrieval", courseService.getServiceType());
            logger.info("CourseService instance: {}", courseService.getClass().getSimpleName());
            
            if (startDate != null && endDate != null) {
                logger.info("Fetching courses for date range: {} to {}", startDate, endDate);
                courseData = courseService.fetchCoursesByDateRange(startDate, endDate);
            } else {
                logger.info("Fetching all courses from service");
                courseData = courseService.fetchAllCourses();
            }
            
            logger.info("Service returned {} courses", courseData != null ? courseData.size() : "null");

            if (courseData != null && !courseData.isEmpty()) {
                logger.info("Successfully loaded {} courses from API", courseData.size());
                
                // Skip already processed items if this is a restart
                if (currentIndex > 0) {
                    courseData = courseData.subList(currentIndex, courseData.size());
                    logger.info("Skipped {} already processed items", currentIndex);
                }
                
                courseIterator = courseData.iterator();
                
                // Store total items for monitoring
                if (stepExecution != null) {
                    stepExecution.getExecutionContext().putInt(TOTAL_ITEMS_KEY, courseData.size());
                }
            } else {
                logger.warn("No course data retrieved from API");
                courseData = List.of();
                courseIterator = courseData.iterator();
            }
            
        } catch (Exception e) {
            logger.error("❌ Error opening CourseItemReader: {}", e.getMessage(), e);
            throw new ItemStreamException("Failed to initialize CourseItemReader", e);
        }
        
        logger.info("✅ CourseItemReader opened successfully with {} courses", 
            courseData != null ? courseData.size() : "null");
    }

    @Override
    public CourseApiDto read() throws Exception {
        logger.info("🔍 CourseItemReader.read() called, iterator available: {}", courseIterator != null);
        
        if (courseIterator != null && courseIterator.hasNext()) {
            CourseApiDto course = courseIterator.next();
            currentIndex++;
            
            if (currentIndex % 10 == 0) {
                logger.info("📖 Read {} courses so far", currentIndex);
            }
            
            logger.debug("📖 Reading course: {}", course.getTitle());
            return course;
        }
        
        logger.info("🏁 Finished reading all courses. Total processed: {}", currentIndex);
        return null; // End of data
    }

    @Override
    public void update(ExecutionContext executionContext) throws ItemStreamException {
        executionContext.putInt(CURRENT_INDEX_KEY, currentIndex);
        logger.debug("Updated execution context with current index: {}", currentIndex);
    }

    @Override
    public void close() throws ItemStreamException {
        logger.info("Closing CourseItemReader. Total items processed: {}", currentIndex);
        courseData = null;
        courseIterator = null;
    }

    // Getters for testing
    public int getCurrentIndex() {
        return currentIndex;
    }

    public int getTotalItems() {
        return courseData != null ? courseData.size() : 0;
    }
}