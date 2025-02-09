package com.ead.authuser.controller;

import com.ead.authuser.configs.security.AuthenticationCurrentUserService;
import com.ead.authuser.dto.ResponsePageUserDto;
import com.ead.authuser.dto.UserRecordDto;
import com.ead.authuser.exception.ErrorRecordResponse;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.service.UserService;
import com.ead.authuser.specification.SpecificationTemplate;
import com.fasterxml.jackson.annotation.JsonView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import static io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.ResponseEntity.status;

@RestController
@RequestMapping("/users")
@Tag(name = "User Controller")
public class UserController {

    private final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;
    private final AuthenticationCurrentUserService authenticationCurrentUserService;
    private final PasswordEncoder passwordEncoder;

    public UserController(
            UserService userService,
            AuthenticationCurrentUserService authenticationCurrentUserService,
            PasswordEncoder passwordEncoder
    ) {
        this.userService = userService;
        this.authenticationCurrentUserService = authenticationCurrentUserService;
        this.passwordEncoder = passwordEncoder;
    }

    @Operation(
            summary = "Buscar todos os usuários.",
            description = """
                    End point responsável buscar todos os dados de usuário.
                    Há opções de refino das buscas com base em filtros (não obrigatórios): userType, userStatus, email, userName, fullName, sort e courseId.
                    Esta API suporta paginação.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Retorna todos os usuários salvos através de paginação.",
                    content = @Content(
                            schema = @Schema(implementation = ResponsePageUserDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do sistema",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            )
    })
    @Parameters({
            @Parameter(
                    in = QUERY,
                    name = "userType",
                    description = "Filtra usuários pelo tipo de usuário no sistema",
                    required = false,
                    examples = {
                            @ExampleObject(name = "Usuário", value = "USER"),
                            @ExampleObject(name = "Estudante", value = "STUDENT"),
                            @ExampleObject(name = "Instrutor", value = "INSTRUCTOR")
                    }

            ),
            @Parameter(
                    in = QUERY,
                    name = "size",
                    description = "Tamanho da página (quantidade de elementos por página).",
                    required = false,
                    example = "1"
            ),
            @Parameter(
                    in = QUERY,
                    name = "page",
                    description = "Número da página desejada na paginação (zero-based, começa em 0). Ex: página 1 = 0, página 2 = 1",
                    required = false,
                    examples = {
                            @ExampleObject(name = "Página 1", value = "0"),
                            @ExampleObject(name = "Página 2", value = "1"),
                            @ExampleObject(name = "Página 3", value = "2")
                    }
            ),
            @Parameter(
                    in = QUERY,
                    name = "sort",
                    description =  """
                                    Ordenação dos resultados no formato: 'creationDate,desc' ou 'creationDate,asc'.
                                    Onde 'desc' ordena do mais recente ao mais antigo e 'asc' do mais antigo ao mais recente.
                                    A ordenação é feita com base no dia de registro no sistema (atributo 'creationDate') do usuário
                                    """,
                    required = false,
                    examples = {
                            @ExampleObject(name = "Ordenação de usuários mais recente", value = "creationDate,asc"),
                            @ExampleObject(name = "Ordenação de usuários mais antiga", value = "creationDate,desc"),
                    }
            ),
            @Parameter(
                    in = QUERY,
                    name = "email",
                    description = "Filtra usuários com base no email cadastrado ou pelo dominío do email usado",
                    required = false,
                    examples = {
                            @ExampleObject(name = "Email cadastrado", value = "ronaldo.melo@gmail.com"),
                            @ExampleObject(name = "Domínio de email usado", value = "@gmail"),
                    }
            ),
            @Parameter(
                    in = QUERY,
                    name = "courseId",
                    description = "Retorna todos os usuários de um curso",
                    required = false,
                    example = "abcdef12-3456-7890-abcd-ef1234567890"
            )
    })
    @PreAuthorize("hasAnyRole('USER')")
    @GetMapping
    public ResponseEntity<ResponsePageUserDto> getAllUsers(
            @Parameter(hidden = true) SpecificationTemplate.UserSpec spec,
            @Parameter(hidden = true) Pageable pageable,
            Authentication authentication
    ) {

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        logger.info("Authentication {}", userDetails.getUsername());

        Page<UserModel> userModelPage = userService.findAll(spec, pageable);
        ResponsePageUserDto responsePageUserDto = null;

        if (!userModelPage.isEmpty()) {
            responsePageUserDto = new ResponsePageUserDto(userModelPage);
        }

        return status(OK).body(responsePageUserDto);
    }

    @PreAuthorize("hasAnyRole('USER')")
    @GetMapping("/{userId}")
    public ResponseEntity<UserModel> getOneUser(@PathVariable("userId") UUID userId) {
        UUID userId1 = authenticationCurrentUserService.getCurrentUser().getUserId();
        if(userId.equals(userId1)) {
            Optional<UserModel> userModel = userService.findbyId(userId);
            return status(OK).body(userModel.get());
        } else {
            throw new AccessDeniedException("Forbidden");
        }

    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Object> deleteUser(@PathVariable("userId") UUID userId) {
        logger.debug("DELETE deleteUser userId received {} ", userId);
        userService.delete(userService.findbyId(userId).get());
        return status(OK).body("User deleted successfully.");
    }

    @PutMapping("/{userId}")
    public ResponseEntity<Object> updateUser(
            @PathVariable("userId") UUID userId,
            @RequestBody
            @Validated(UserRecordDto.UserView.UserPut.class)
            @JsonView(UserRecordDto.UserView.UserPut.class)
            UserRecordDto userRecordDto
    ) {
        logger.debug("UPDATE updateUser userId received {} ", userId);
        UserModel userModel = userService.updateUser(userRecordDto, userService.findbyId(userId).get());
        logger.info("UPDATED updateUser userId received {} ", userId);
        return status(OK).body(userModel);
    }

    @PutMapping("/{userId}/password")
    public ResponseEntity<Object> updatePassword(
            @PathVariable("userId") UUID userId,
            @RequestBody
            @Validated(UserRecordDto.UserView.PasswordPut.class)
            @JsonView(UserRecordDto.UserView.PasswordPut.class)
            UserRecordDto userRecordDto
    ) {
        logger.debug("UPDATE passwordUser userId received {} ", userId);
        Optional<UserModel> userModelOp = userService.findbyId(userId);

        if (!passwordEncoder.matches(userRecordDto.oldPassword(), userModelOp.get().getPassword())) {
            logger.warn("Mismatched old password! userdId {}", userId);
            return status(CONFLICT).body("Error: Mismatched old password!");
        }
        userService.updatePassword(userRecordDto, userModelOp.get());
        logger.info("UPDATED passwordUser userId received {} ", userId);
        return ResponseEntity.status(OK).body("Password updated sucessfully.");
    }

    @PutMapping("/{userId}/image")
    public ResponseEntity<Object> updateImage(
            @PathVariable("userId") UUID userId,
            @RequestBody
            @Validated(UserRecordDto.UserView.ImagePut.class)
            @JsonView(UserRecordDto.UserView.ImagePut.class)
            UserRecordDto userRecordDto
    ) {
        logger.debug("UPDATE imageUser userRecordDto received {} ", userRecordDto);
        Optional<UserModel> userModelOp = userService.findbyId(userId);
        UserModel userModel = userService.updateImage(userRecordDto, userModelOp.get());
        logger.info("UPDATED imagedUser userId received {} ", userId);
        return status(OK).body(userModel);
    }

}