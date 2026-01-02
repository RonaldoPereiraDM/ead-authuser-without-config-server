package com.ead.authuser.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(
        description = "Response expected when the user exclusion have success",
        type = "object"
)
public record DeleteUserResponseDTO(
        @Schema(description = "Message expected", example = "User deleted successfully.")
        String message
) { }