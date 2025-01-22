package com.ead.authuser.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Tipo de usuário no sistema")
public enum UserType {
    @Schema(description = "Possui total acesso as funcionalidades do sistema")
    ADMIN,
    @Schema(description = "Usuário comum do sistema")
    USER,
    @Schema(description = "Tem permissão para inscrever-se e cancelar inscrição em cursos")
    STUDENT,
    @Schema(description = "Status do pedido")
    INSTRUCTOR
}