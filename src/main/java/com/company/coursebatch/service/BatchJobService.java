package com.company.coursebatch.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class BatchJobService {

    private static final Logger logger = LoggerFactory.getLogger(BatchJobService.class);

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job courseDataImportJob;

    /**
     * Launch course data import job with default parameters
     */
    public JobExecution launchCourseImportJob() {
        return launchCourseImportJob(new HashMap<>());
    }

    /**
     * Launch course data import job with custom parameters
     */
    public JobExecution launchCourseImportJob(Map<String, Object> parameters) {
        logger.info("Launching Course Data Import Job with parameters: {}", parameters);

        try {
            JobParameters jobParameters = createJobParameters(parameters);
            JobExecution jobExecution = jobLauncher.run(courseDataImportJob, jobParameters);
            
            logger.info("Job launched successfully with ID: {}", jobExecution.getJobId());
            return jobExecution;
            
        } catch (JobExecutionAlreadyRunningException e) {
            logger.error("Job is already running: {}", e.getMessage());
            throw new RuntimeException("Job is already running", e);
        } catch (JobRestartException e) {
            logger.error("Job restart failed: {}", e.getMessage());
            throw new RuntimeException("Job restart failed", e);
        } catch (JobInstanceAlreadyCompleteException e) {
            logger.error("Job instance already complete: {}", e.getMessage());
            throw new RuntimeException("Job instance already complete", e);
        } catch (JobParametersInvalidException e) {
            logger.error("Invalid job parameters: {}", e.getMessage());
            throw new RuntimeException("Invalid job parameters", e);
        } catch (Exception e) {
            logger.error("Unexpected error launching job: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to launch job", e);
        }
    }

    /**
     * Launch job with date range filter
     */
    public JobExecution launchCourseImportJobWithDateRange(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("startDate", startDate);
        parameters.put("endDate", endDate);
        return launchCourseImportJob(parameters);
    }

    /**
     * Launch job with custom batch size
     */
    public JobExecution launchCourseImportJobWithBatchSize(int batchSize) {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("batchSize", batchSize);
        return launchCourseImportJob(parameters);
    }

    /**
     * Launch job with force refresh (skip duplicate checks)
     */
    public JobExecution launchCourseImportJobWithForceRefresh() {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("forceRefresh", true);
        return launchCourseImportJob(parameters);
    }

    /**
     * Create JobParameters from parameter map
     */
    private JobParameters createJobParameters(Map<String, Object> parameters) {
        JobParametersBuilder builder = new JobParametersBuilder();
        
        // Add timestamp to ensure unique job instances
        builder.addDate("timestamp", new Date());
        
        // Process custom parameters
        for (Map.Entry<String, Object> entry : parameters.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            
            if (value instanceof String) {
                builder.addString(key, (String) value);
            } else if (value instanceof Long) {
                builder.addLong(key, (Long) value);
            } else if (value instanceof Integer) {
                builder.addLong(key, ((Integer) value).longValue());
            } else if (value instanceof Double) {
                builder.addDouble(key, (Double) value);
            } else if (value instanceof LocalDate) {
                Date date = Date.from(((LocalDate) value).atStartOfDay(ZoneId.systemDefault()).toInstant());
                builder.addDate(key, date);
            } else if (value instanceof LocalDateTime) {
                Date date = Date.from(((LocalDateTime) value).atZone(ZoneId.systemDefault()).toInstant());
                builder.addDate(key, date);
            } else if (value instanceof Boolean) {
                builder.addString(key, value.toString());
            } else {
                builder.addString(key, value.toString());
            }
        }
        
        return builder.toJobParameters();
    }

    /**
     * Get job execution status
     */
    public String getJobExecutionStatus(Long jobExecutionId) {
        // This would typically query the job repository for status
        // For now, return a placeholder
        return "RUNNING"; // or COMPLETED, FAILED, etc.
    }

    /**
     * Check if job is currently running
     */
    public boolean isJobRunning() {
        // This would typically check the job repository for running instances
        // For now, return false
        return false;
    }

    /**
     * Validate job parameters
     */
    public boolean validateJobParameters(Map<String, Object> parameters) {
        try {
            // Check date range validity
            if (parameters.containsKey("startDate") && parameters.containsKey("endDate")) {
                LocalDate startDate = (LocalDate) parameters.get("startDate");
                LocalDate endDate = (LocalDate) parameters.get("endDate");
                
                if (startDate.isAfter(endDate)) {
                    logger.error("Start date {} is after end date {}", startDate, endDate);
                    return false;
                }
                
                // Check if date range is reasonable (not more than 5 years)
                if (startDate.isBefore(LocalDate.now().minusYears(5)) || 
                    endDate.isAfter(LocalDate.now().plusYears(2))) {
                    logger.error("Date range is outside reasonable bounds: {} to {}", startDate, endDate);
                    return false;
                }
            }
            
            // Check batch size validity
            if (parameters.containsKey("batchSize")) {
                Integer batchSize = (Integer) parameters.get("batchSize");
                if (batchSize <= 0 || batchSize > 1000) {
                    logger.error("Batch size {} is outside valid range (1-1000)", batchSize);
                    return false;
                }
            }
            
            return true;
            
        } catch (Exception e) {
            logger.error("Error validating job parameters: {}", e.getMessage());
            return false;
        }
    }
}