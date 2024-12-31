package com.ead.authuser.dto;

import com.ead.authuser.enums.CourseLevel;
import com.ead.authuser.enums.CourseStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.UUID;

@JsonIgnoreProperties(allowGetters = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CourseRecordDto(
        String name,
        String description,
        CourseStatus courseStatus,
        CourseLevel courseLevel,
        UUID userInstructor,
        String imageUrl
) {
}