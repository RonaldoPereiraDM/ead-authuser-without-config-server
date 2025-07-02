package com.ead.authuser.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public record DataMapper (
        @Value("classpath:course_service_response_body_json/AllStudentCousersList.json")
        Resource listCharactersOK
){ }