package com.company.coursebatch.controller;

import com.company.coursebatch.service.BatchJobService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/batch")
public class BatchJobController {

    private static final Logger logger = LoggerFactory.getLogger(BatchJobController.class);

    @Autowired
    private BatchJobService batchJobService;

    /**
     * Launch course import job with default parameters
     */
    @PostMapping("/courses/import")
    public ResponseEntity<Map<String, Object>> launchCourseImportJob() {
        logger.info("Received request to launch course import job");
        
        try {
            JobExecution jobExecution = batchJobService.launchCourseImportJob();
            
            Map<String, Object> response = new HashMap<>();
            response.put("jobId", jobExecution.getJobId());
            response.put("jobInstanceId", jobExecution.getJobInstance().getInstanceId());
            response.put("status", jobExecution.getStatus().toString());
            response.put("startTime", jobExecution.getStartTime());
            response.put("message", "Job launched successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error launching course import job: {}", e.getMessage());
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to launch job");
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Launch course import job with date range filter
     */
    @PostMapping("/courses/import/date-range")
    public ResponseEntity<Map<String, Object>> launchCourseImportJobWithDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        logger.info("Received request to launch course import job with date range: {} to {}", startDate, endDate);
        
        try {
            JobExecution jobExecution = batchJobService.launchCourseImportJobWithDateRange(startDate, endDate);
            
            Map<String, Object> response = new HashMap<>();
            response.put("jobId", jobExecution.getJobId());
            response.put("jobInstanceId", jobExecution.getJobInstance().getInstanceId());
            response.put("status", jobExecution.getStatus().toString());
            response.put("startTime", jobExecution.getStartTime());
            response.put("parameters", Map.of("startDate", startDate, "endDate", endDate));
            response.put("message", "Job launched successfully with date range filter");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error launching course import job with date range: {}", e.getMessage());
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to launch job");
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Launch course import job with custom batch size
     */
    @PostMapping("/courses/import/batch-size/{batchSize}")
    public ResponseEntity<Map<String, Object>> launchCourseImportJobWithBatchSize(
            @PathVariable int batchSize) {
        
        logger.info("Received request to launch course import job with batch size: {}", batchSize);
        
        if (batchSize <= 0 || batchSize > 1000) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Invalid batch size");
            errorResponse.put("message", "Batch size must be between 1 and 1000");
            return ResponseEntity.badRequest().body(errorResponse);
        }
        
        try {
            JobExecution jobExecution = batchJobService.launchCourseImportJobWithBatchSize(batchSize);
            
            Map<String, Object> response = new HashMap<>();
            response.put("jobId", jobExecution.getJobId());
            response.put("jobInstanceId", jobExecution.getJobInstance().getInstanceId());
            response.put("status", jobExecution.getStatus().toString());
            response.put("startTime", jobExecution.getStartTime());
            response.put("parameters", Map.of("batchSize", batchSize));
            response.put("message", "Job launched successfully with custom batch size");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error launching course import job with batch size: {}", e.getMessage());
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to launch job");
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Launch course import job with force refresh
     */
    @PostMapping("/courses/import/force-refresh")
    public ResponseEntity<Map<String, Object>> launchCourseImportJobWithForceRefresh() {
        logger.info("Received request to launch course import job with force refresh");
        
        try {
            JobExecution jobExecution = batchJobService.launchCourseImportJobWithForceRefresh();
            
            Map<String, Object> response = new HashMap<>();
            response.put("jobId", jobExecution.getJobId());
            response.put("jobInstanceId", jobExecution.getJobInstance().getInstanceId());
            response.put("status", jobExecution.getStatus().toString());
            response.put("startTime", jobExecution.getStartTime());
            response.put("parameters", Map.of("forceRefresh", true));
            response.put("message", "Job launched successfully with force refresh");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error launching course import job with force refresh: {}", e.getMessage());
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to launch job");
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Get job execution status
     */
    @GetMapping("/jobs/{jobExecutionId}/status")
    public ResponseEntity<Map<String, Object>> getJobStatus(@PathVariable Long jobExecutionId) {
        logger.info("Received request for job status: {}", jobExecutionId);
        
        try {
            String status = batchJobService.getJobExecutionStatus(jobExecutionId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("jobExecutionId", jobExecutionId);
            response.put("status", status);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting job status: {}", e.getMessage());
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to get job status");
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Check if any job is currently running
     */
    @GetMapping("/jobs/running")
    public ResponseEntity<Map<String, Object>> isJobRunning() {
        logger.info("Received request to check if job is running");
        
        try {
            boolean isRunning = batchJobService.isJobRunning();
            
            Map<String, Object> response = new HashMap<>();
            response.put("isRunning", isRunning);
            response.put("message", isRunning ? "Job is currently running" : "No job is currently running");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error checking job status: {}", e.getMessage());
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to check job status");
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}