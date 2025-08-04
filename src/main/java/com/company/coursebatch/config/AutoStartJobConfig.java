package com.company.coursebatch.config;

import com.company.coursebatch.service.BatchJobService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuration to automatically start the batch job on application startup
 * This runs after the ServiceConfig to ensure services are initialized
 */
@Configuration
@ConditionalOnProperty(
    value = "course.batch.auto-start", 
    havingValue = "true", 
    matchIfMissing = true
)
@Order(2) // Run after ServiceConfig
public class AutoStartJobConfig implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(AutoStartJobConfig.class);

    @Autowired
    private BatchJobService batchJobService;

    @Override
    public void run(String... args) throws Exception {
        logger.info("🚀 Auto-starting Course Data Import Job...");
        
        // Add a small delay to ensure all services are fully initialized
        Thread.sleep(1000);
        
        try {
            // Check if any job is already running
            if (batchJobService.isJobRunning()) {
                logger.warn("⚠️  A batch job is already running. Skipping auto-start.");
                return;
            }
            
            // Launch job with default parameters
            Map<String, Object> jobParameters = new HashMap<>();
            jobParameters.put("autoStart", true);
            jobParameters.put("batchSize", 50); // Smaller batch size for startup
            
            var jobExecution = batchJobService.launchCourseImportJob(jobParameters);
            
            logger.info("✅ Course Data Import Job started successfully!");
            logger.info("📊 Job ID: {}, Instance ID: {}", 
                jobExecution.getJobId(), 
                jobExecution.getJobInstance().getInstanceId());
            
        } catch (Exception e) {
            logger.error("❌ Failed to auto-start batch job: {}", e.getMessage(), e);
            logger.info("💡 You can manually start the job using the REST API:");
            logger.info("   POST http://localhost:8080/api/batch/courses/import");
        }
    }
}