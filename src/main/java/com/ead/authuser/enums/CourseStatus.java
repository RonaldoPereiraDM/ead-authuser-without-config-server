package com.ead.authuser.enums;

import io.swagger.v3.oas.annotations.media.Schema;

public enum CourseStatus {

    @Schema(description = "Curso em andamento, disponível para acesso pelos alunos")
    IN_PROGRESS,

    @Schema(description = "Curso concluído, finalizado com sucesso")
    CONCLUDED;
}
