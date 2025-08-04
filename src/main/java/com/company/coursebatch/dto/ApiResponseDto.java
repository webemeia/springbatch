package com.company.coursebatch.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class ApiResponseDto {

    @JsonProperty("data")
    private List<CourseApiDto> data;

    @JsonProperty("pagination")
    private PaginationDto pagination;

    // Default constructor
    public ApiResponseDto() {}

    // Constructor
    public ApiResponseDto(List<CourseApiDto> data, PaginationDto pagination) {
        this.data = data;
        this.pagination = pagination;
    }

    // Getters and Setters
    public List<CourseApiDto> getData() {
        return data;
    }

    public void setData(List<CourseApiDto> data) {
        this.data = data;
    }

    public PaginationDto getPagination() {
        return pagination;
    }

    public void setPagination(PaginationDto pagination) {
        this.pagination = pagination;
    }

    @Override
    public String toString() {
        return "ApiResponseDto{" +
                "data=" + (data != null ? data.size() + " items" : "null") +
                ", pagination=" + pagination +
                '}';
    }
}