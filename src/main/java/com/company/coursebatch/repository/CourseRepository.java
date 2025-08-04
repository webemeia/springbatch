package com.company.coursebatch.repository;

import com.company.coursebatch.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    /**
     * Find courses by date range
     */
    @Query("SELECT c FROM Course c WHERE c.startDate >= :startDate AND c.endDate <= :endDate")
    List<Course> findCoursesByDateRange(@Param("startDate") LocalDate startDate, 
                                       @Param("endDate") LocalDate endDate);

    /**
     * Find courses that are currently active (ongoing)
     */
    @Query("SELECT c FROM Course c WHERE :currentDate BETWEEN c.startDate AND c.endDate")
    List<Course> findActiveCourses(@Param("currentDate") LocalDate currentDate);

    /**
     * Find courses starting after a specific date
     */
    List<Course> findByStartDateAfter(LocalDate date);

    /**
     * Find courses by title containing a keyword (case insensitive)
     */
    @Query("SELECT c FROM Course c WHERE LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Course> findByTitleContainingIgnoreCase(@Param("keyword") String keyword);

    /**
     * Check if a course exists by ID
     */
    boolean existsById(Long id);

    /**
     * Find course by ID with optional
     */
    Optional<Course> findById(Long id);
}