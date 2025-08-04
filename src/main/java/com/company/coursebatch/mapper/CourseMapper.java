package com.company.coursebatch.mapper;

import com.company.coursebatch.dto.CourseApiDto;
import com.company.coursebatch.model.Course;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CourseMapper {

    /**
     * Convert CourseApiDto to Course entity
     */
    public Course toEntity(CourseApiDto dto) {
        if (dto == null) {
            return null;
        }

        Course course = new Course();
        course.setId(dto.getId());
        course.setTitle(dto.getTitle() != null ? dto.getTitle().trim() : null);
        course.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : null);
        course.setStartDate(dto.getStartDate());
        course.setEndDate(dto.getEndDate());

        return course;
    }

    /**
     * Convert Course entity to CourseApiDto
     */
    public CourseApiDto toDto(Course entity) {
        if (entity == null) {
            return null;
        }

        return new CourseApiDto(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getStartDate(),
                entity.getEndDate()
        );
    }

    /**
     * Convert list of CourseApiDto to list of Course entities
     */
    public List<Course> toEntityList(List<CourseApiDto> dtos) {
        if (dtos == null) {
            return null;
        }

        return dtos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }

    /**
     * Convert list of Course entities to list of CourseApiDto
     */
    public List<CourseApiDto> toDtoList(List<Course> entities) {
        if (entities == null) {
            return null;
        }

        return entities.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Update existing Course entity with data from CourseApiDto
     */
    public Course updateEntity(Course existingEntity, CourseApiDto dto) {
        if (existingEntity == null || dto == null) {
            return existingEntity;
        }

        existingEntity.setTitle(dto.getTitle() != null ? dto.getTitle().trim() : existingEntity.getTitle());
        existingEntity.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : existingEntity.getDescription());
        existingEntity.setStartDate(dto.getStartDate() != null ? dto.getStartDate() : existingEntity.getStartDate());
        existingEntity.setEndDate(dto.getEndDate() != null ? dto.getEndDate() : existingEntity.getEndDate());

        return existingEntity;
    }
}