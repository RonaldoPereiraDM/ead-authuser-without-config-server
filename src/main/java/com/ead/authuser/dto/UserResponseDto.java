package com.ead.authuser.dto;

import com.ead.authuser.controller.UserController;
import com.ead.authuser.enums.UserStatus;
import com.ead.authuser.enums.UserType;
import com.ead.authuser.models.UserModel;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.hateoas.Link;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

public record UserResponseDto(

        @Schema(
                description = "Id do usuário",
                example = "66d95ac3-2e75-4fee-9a6f-515d49f8caed"
        )
        UUID userId,

        @Schema(
                description = "Username do usuário",
                example = "ronaldo.melo"
        )
        String userName,

        @Schema(
                description = "Email do usuário",
                example = "ronaldo.melo@gmail.com"
        )
        String email,

        @Schema(
                description = "Passoword do usuário",
                example = "ron@Melo94"
        )
        String password,

        @Schema(
                description = "Nome completo do usuário",
                example = "Ana Martins Silva"
        )
        String fullName,

        @Schema(
                description = "Status do usuário no sistema"
        )
        UserStatus userStatus,

        @Schema(
                description = "Tipo de usuário no sistema"
        )
        UserType userType,

        @Schema(
                description = "Telefone de contato do usuário",
                example = "011985424569"
        )
        String phoneNumber,

        @Schema(
                description = "Url da imagem da conta do usuário",
                example = "https://example.com/images/carlos_silva.gif"
        )
        String imageUrl,

        @Schema(
                description = "Data de criação da conta do usuário",
                example = "2025-01-21T18:11:22Z"
        )
        LocalDateTime creationDate,

        @Schema(
                description = "Data da ultima alteração na conta do usuário",
                example = "2025-01-21T18:11:22Z"
        )
        LocalDateTime lastUpdateDate,
        @Schema(
                description = "Link HATEOAS para recursos relacionados"
        )
        List<LinkUserResponseDto> links
) {
    public static UserResponseDto fromModel(UserModel userModel) {
        UUID userId = userModel.getUserId();
        Link hateoasLink = getHateoasLinks(userId);
        String rel = hateoasLink.getRel().toString();
        String href = hateoasLink.getHref();

        LinkUserResponseDto linkUserResponseDto = new LinkUserResponseDto(rel, href);
        List<LinkUserResponseDto> linkUserResponseDtoList = List.of(linkUserResponseDto);

        return new UserResponseDto(
                userId,
                userModel.getUsername(),
                userModel.getEmail(),
                userModel.getPassword(),
                userModel.getFullName(),
                userModel.getUserStatus(),
                userModel.getUserType(),
                userModel.getPhoneNumber(),
                userModel.getImageUrl(),
                userModel.getCreationDate(),
                userModel.getLastUpdateDate(),
                linkUserResponseDtoList
        );
    }

    public static Link getHateoasLinks(UUID userId) {
        return linkTo(methodOn(UserController.class).getOneUser(userId)).withSelfRel();
    }
}