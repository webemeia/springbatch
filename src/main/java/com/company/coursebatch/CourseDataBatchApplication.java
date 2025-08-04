package com.company.coursebatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class CourseDataBatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(CourseDataBatchApplication.class, args);
    }

}