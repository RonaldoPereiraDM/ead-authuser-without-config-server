package com.ead.authuser.enums;

import io.swagger.v3.oas.annotations.media.Schema;

public enum CourseLevel {

    @Schema(description = "Nível iniciante - Para pessoas sem conhecimento prévio")
    BEGINNER,

    @Schema(description = "Nível intermediário - Requer conhecimentos básicos")
    INTERMEDIARY,

    @Schema(description = "Nível avançado - Para pessoas com experiência na área")
    ADVANCED;
}