package com.ead.authuser.dto;

import com.ead.authuser.validations.PasswordConstraint;
import com.fasterxml.jackson.annotation.JsonView;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRecordDto(

        @Schema(
                description = "Username login de usuário no sistema",
                example = "ronaldo.melo"
        )
        @NotBlank(groups = UserView.RegistrationPost.class, message = "Username is mandatory")
        @Size(min = 4, max = 50, message = "Size must be between 4 and 50")
        @JsonView(UserView.RegistrationPost.class)
        String userName,

        @Schema(
                description = "Email do usuário",
                example = "ronaldo.melo@gmail.com"
        )
        @NotBlank(groups = UserView.RegistrationPost.class, message = "Email is mandatory")
        @Email(groups = UserView.RegistrationPost.class, message = "Email must be in the expected format")
        @JsonView(UserView.RegistrationPost.class)
        String email,

        @Schema(
                description = "Senha do usuário",
                example = "ron@1994_"
        )
        @NotBlank(groups = {UserView.RegistrationPost.class, UserView.PasswordPut.class}, message = "Password is mandatory")
        @Size(groups = {UserView.RegistrationPost.class, UserView.PasswordPut.class}, min = 4, max = 20, message = "Password must be between 4 and 20")
        @PasswordConstraint(groups = {UserView.RegistrationPost.class, UserView.PasswordPut.class})
        @JsonView({UserView.RegistrationPost.class, UserView.PasswordPut.class})
        String password,

        @NotBlank(groups = UserView.PasswordPut.class, message = "Old Password is mandatory")
        @Size(groups = UserView.PasswordPut.class, min = 4, max = 20, message = "Password must be between 4 and 50")
        @PasswordConstraint(groups = UserView.PasswordPut.class)
        @JsonView(UserView.PasswordPut.class)
        String oldPassword,

        @Schema(
                description = "Nome completo de usuário",
                example = "Ronaldo Pereira de Melo"
        )
        @NotBlank(groups = {UserView.RegistrationPost.class, UserView.UserPut.class}, message = "FullName is mandatory")
        @JsonView({UserView.RegistrationPost.class, UserView.UserPut.class})
        String fullName,

        @Schema(
                description = "Contado de telefone do usuário",
                example = "092954154448"
        )
        @NotBlank(groups = {UserView.RegistrationPost.class, UserView.UserPut.class}, message = "PhoneNumber is mandatory")
        @JsonView({UserView.RegistrationPost.class, UserView.UserPut.class})
        String phoneNumber,

        @Schema(
                description = "Imagem de perfil do usuário",
                example = "https://aws.com/images/iujasdnfij.jpg"
        )
        @NotBlank(groups = UserView.ImagePut.class, message = "Image URL is mandatory")
        @JsonView(UserView.ImagePut.class)
        String imageUrl

) {

    public interface UserView {
        interface RegistrationPost{}
        interface UserPut{}
        interface PasswordPut{}
        interface ImagePut{}
    }

}