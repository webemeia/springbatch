package com.company.coursebatch.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

/**
 * Listener to log job completion status and statistics
 */
@Component
public class JobCompletionListener implements JobExecutionListener {

    private static final Logger logger = LoggerFactory.getLogger(JobCompletionListener.class);

    @Override
    public void beforeJob(JobExecution jobExecution) {
        logger.info("🏁 Starting Job: {} with parameters: {}", 
            jobExecution.getJobInstance().getJobName(),
            jobExecution.getJobParameters());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        BatchStatus status = jobExecution.getStatus();
        String jobName = jobExecution.getJobInstance().getJobName();
        
        if (status == BatchStatus.COMPLETED) {
            logger.info("✅ Job '{}' completed successfully!", jobName);
            
            // Log execution statistics
            jobExecution.getStepExecutions().forEach(stepExecution -> {
                logger.info("📊 Step '{}' statistics:", stepExecution.getStepName());
                logger.info("   Read: {}", stepExecution.getReadCount());
                logger.info("   Processed: {}", stepExecution.getFilterCount());
                logger.info("   Written: {}", stepExecution.getWriteCount());
                logger.info("   Skipped: {}", stepExecution.getSkipCount());
            });
            

        } else if (status == BatchStatus.FAILED) {
            logger.error("❌ Job '{}' failed!", jobName);
            
            // Log failure details
            jobExecution.getStepExecutions().forEach(stepExecution -> {
                if (!stepExecution.getFailureExceptions().isEmpty()) {
                    logger.error("💥 Step '{}' failed with exceptions:", stepExecution.getStepName());
                    stepExecution.getFailureExceptions().forEach(throwable -> 
                        logger.error("   Error: {}", throwable.getMessage()));
                }
            });
            
        } else {
            logger.warn("⚠️  Job '{}' finished with status: {}", jobName, status);
        }
    }
}