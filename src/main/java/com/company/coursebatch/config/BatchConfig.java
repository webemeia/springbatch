package com.company.coursebatch.config;

import com.company.coursebatch.batch.CourseItemProcessor;
import com.company.coursebatch.batch.CourseItemReader;
import com.company.coursebatch.batch.CourseItemWriter;
import com.company.coursebatch.dto.CourseApiDto;
import com.company.coursebatch.model.Course;
import com.company.coursebatch.service.CourseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {

    private static final Logger logger = LoggerFactory.getLogger(BatchConfig.class);

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    @Qualifier("primaryTransactionManager")
    private PlatformTransactionManager primaryTransactionManager;

    @Autowired
    private CourseService courseService;

    @Autowired
    private CourseItemProcessor courseItemProcessor;

    @Autowired
    private CourseItemWriter courseItemWriter;

    @Autowired
    private JobCompletionListener jobCompletionListener;

    /**
     * Course Data Import Job
     */
    @Bean
    public Job courseDataImportJob() {
        return new JobBuilder("courseDataImportJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .listener(jobCompletionListener)
                .start(importCoursesStep())
                .build();
    }

    /**
     * Import Courses Step
     */
    @Bean
    public Step importCoursesStep() {
        return new StepBuilder("importCoursesStep", jobRepository)
                .<CourseApiDto, Course>chunk(100, primaryTransactionManager)
                .reader(courseItemReader())
                .processor(courseItemProcessor)
                .writer(courseItemWriter)
                .listener(stepExecutionListener())
                .faultTolerant()
                .skipLimit(skipLimit())
                .skip(Exception.class)
                .noSkip(IllegalArgumentException.class)
                .retryLimit(retryLimit())
                .retry(Exception.class)
                .noRetry(IllegalArgumentException.class)
                .build();
    }

    /**
     * Course Item Reader
     */
    @Bean
    public ItemReader<CourseApiDto> courseItemReader() {
        CourseItemReader reader = new CourseItemReader(courseService);
        logger.info("🏗️ Created CourseItemReader with service: {}", courseService.getServiceType());
        return reader;
    }


    /**
     * Step Execution Listener
     */
    @Bean
    public StepExecutionListener stepExecutionListener() {
        return new StepExecutionListener() {
            @Override
            public void beforeStep(org.springframework.batch.core.StepExecution stepExecution) {
                logger.info("Starting step: {}", stepExecution.getStepName());
            }

            @Override
            public org.springframework.batch.core.ExitStatus afterStep(org.springframework.batch.core.StepExecution stepExecution) {
                logger.info("Step {} completed with status: {}. Read: {}, Written: {}, Skipped: {}", 
                    stepExecution.getStepName(),
                    stepExecution.getStatus(),
                    stepExecution.getReadCount(),
                    stepExecution.getWriteCount(),
                    stepExecution.getSkipCount());
                return stepExecution.getExitStatus();
            }
        };
    }


    /**
     * Skip Limit - Maximum number of items to skip before failing the step
     */
    @Bean
    public Integer skipLimit() {
        return 50; // Skip up to 50 records before failing
    }

    /**
     * Retry Limit - Maximum number of retry attempts for transient failures
     */
    @Bean
    public Integer retryLimit() {
        return 3; // Retry up to 3 times
    }

    /**
     * Async Job Launcher Configuration (Optional)
     */
    @Bean
    public org.springframework.core.task.TaskExecutor taskExecutor() {
        org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor executor = 
            new org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("CourseImport-");
        executor.initialize();
        return executor;
    }
}