package com.ead.authuser.dto;

import com.ead.authuser.enums.CourseLevel;
import com.ead.authuser.enums.CourseStatus;
import com.ead.authuser.models.CourseModel;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@JsonIgnoreProperties(allowGetters = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(
        name = "CourseRecord",
        description = "Dados de um curso no sistema",
        example = """
                {
                    "name": "Java Avançado para Desenvolvedores",
                    "description": "Curso completo de Java com foco em conceitos avançados, padrões de projeto e boas práticas de desenvolvimento.",
                    "courseStatus": "IN_PROGRESS",
                    "courseLevel": "INTERMEDIARY",
                    "userInstructor": "28a0cf7e-9f79-49a5-9673-951ddcccebb5",
                    "imageUrl": "https://example.com/courses/java-advanced.jpg"
                }
                """
)
public record CourseRecordDto(
        @Schema(
                description = "Nome do curso",
                example = "Java Avançado para Desenvolvedores",
                requiredMode = Schema.RequiredMode.REQUIRED,
                minLength = 3,
                maxLength = 100
        )
        String name,

        @Schema(
                description = "Descrição detalhada do curso, incluindo objetivos e conteúdo programático",
                example = "Curso completo de Java com foco em conceitos avançados, padrões de projeto e boas práticas de desenvolvimento. Inclui tópicos como Collections, Streams, Programação Funcional e Spring Framework.",
                requiredMode = Schema.RequiredMode.REQUIRED,
                minLength = 10,
                maxLength = 1000
        )
        String description,

        @Schema(
                description = "Status atual do curso no sistema",
                example = "IN_PROGRESS",
                requiredMode = Schema.RequiredMode.REQUIRED,
                allowableValues = {"IN_PROGRESS", "CONCLUDED"},
                enumAsRef = true
        )
        CourseStatus courseStatus,

        @Schema(
                description = "Nível de dificuldade do curso",
                example = "INTERMEDIARY",
                requiredMode = Schema.RequiredMode.REQUIRED,
                allowableValues = {"BEGINNER", "INTERMEDIARY", "ADVANCED"},
                enumAsRef = true
        )
        CourseLevel courseLevel,

        @Schema(
                description = "Identificador único do instrutor responsável pelo curso",
                example = "28a0cf7e-9f79-49a5-9673-951ddcccebb5",
                requiredMode = Schema.RequiredMode.REQUIRED,
                format = "uuid",
                pattern = "^{8}-[0-9a-f][0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$"
        )
        UUID userInstructor,

        @Schema(
                description = "URL da imagem de capa do curso",
                example = "https://example.com/courses/java-advanced.jpg",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED,
                format = "uri",
                pattern = "^https?://.*\\.(jpg|jpeg|png|gif|webp)$"
        )
        String imageUrl
) {
    public static CourseRecordDto fromModel(CourseModel courseModel) {
        return new CourseRecordDto(
                courseModel.getName(),
                courseModel.getDescription(),
                courseModel.getCourseStatus(),
                courseModel.getCourseLevel(),
                courseModel.getUserInstructor(),
                courseModel.getImageUrl()
        );
    }
}