package com.ead.authuser.controller;

import com.ead.authuser.configs.security.AuthenticationCurrentUserService;
import com.ead.authuser.dto.ResponsePageUserDto;
import com.ead.authuser.dto.UserRecordDto;
import com.ead.authuser.dto.response.DeleteUserResponseDTO;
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
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import static io.swagger.v3.oas.annotations.enums.ParameterIn.*;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.ResponseEntity.status;

@RestController
@RequestMapping("/users")
@Tag(name = "UserController", description = "API para gerenciamento de usuários do sistema")
@SecurityRequirement(name = "Bearer Authentication")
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
                    responseCode = "400",
                    description = "Dados inválidos na requisição",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Token inválido, expirado ou ausente",
                    content = @Content(schema = @Schema(implementation = ErrorRecordResponse.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = """
                Acesso negado por falta de permissões. Ocorre quando:
                - Usuário não possui role USER ou superior
                - Token válido mas sem autorização para listar usuários
                """,
                    content = @Content(schema = @Schema(implementation = ErrorRecordResponse.class))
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
                    in = HEADER,
                    name = "Authorization",
                    description =
                        """
                        Token de autenticação Bearer JWT para autorizar o acesso ao endpoint.
                        
                        Formato: 'Bearer {token}'
                        
                        O token deve ser válido e não expirado. Contém as informações de 
                        autenticação e autorização do usuário, incluindo roles e permissões.
                        """,
                    required = true,
                    examples = {
                            @ExampleObject(
                                    name = "Token Bearer",
                                    value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"
                            )
                    }
            ),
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

    @Operation(
            summary = "Buscar usuário por ID",
            description = "Retorna os dados de um usuário específico. O usuário só pode acessar seus próprios dados.",
            tags = {"UserController"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuário encontrado com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos na requisição",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description =
                            """
                            Token inválido ou usuário não autenticado.
                            """,
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
            )),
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
                    in = HEADER,
                    name = "Authorization",
                    description =
                            """
                            Token de autenticação Bearer JWT para autorizar o acesso ao endpoint.
                            
                            Formato: 'Bearer token {token}'
                            
                            O token deve ser válido e não expirado. Contém as informações de 
                            autenticação e autorização do usuário, incluindo roles e permissões.
                            """,
                    required = true,
                    examples = {
                            @ExampleObject(
                                    name = "Token Bearer",
                                    value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"
                            )
                    }
            ),
            @Parameter(
                    in = PATH,
                    name = "userId",
                    description = "Identificador único do usuário no sistema",
                    required = true,
                    examples = {
                            @ExampleObject(name = "userId", value = "e2182fd0-ad47-494e-b247-04fa842b1218"),
                    }
            )
    })
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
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

    @Operation(
            summary = "Remover um usuário",
            description =
                    """
                    Remove permanentemente um usuário do sistema pelo identificador único.
                    \s
                    A exclusão do usuário no serviço AuthUser é propagada assincronamente
                    para os microsserviços associados, mantendo consistência entre as bases
                    de dados. Todos os dados associados ao usuário removido nos demais
                    serviços são excluídos ou desvinculados.
                    \s
                    Requer autenticação prévia. A remoção será permitida apenas se:
                    - O usuário solicitante possuir perfil ADMIN
                    - O token de autenticação confirmar que o solicitante é o próprio
                    usuário a ser removido (auto-exclusão)
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuário removido com sucesso.",
                    content = @Content(
                            schema = @Schema(implementation = DeleteUserResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos na requisição",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Token inválido ou usuário não autenticado.",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description =
                            """
                            Usuário não autorizado. Ocorre quando o solicitante não é ADMIN ou
                            não é o proprietário da conta a ser removida.
                            """,
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado para o identificador informado.",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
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
                    in = HEADER,
                    name = "token",
                    description =
                            """
                            Token de autenticação Bearer JWT para autorizar o acesso ao endpoint.
                            
                            Formato: 'Bearer {token}'
                            
                            O token deve ser válido e não expirado. Contém as informações de 
                            autenticação e autorização do usuário, incluindo roles e permissões.
                            """,
                    required = true,
                    examples = {
                            @ExampleObject(
                                    name = "Token Bearer",
                                    value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"
                            )
                    }
            ),
            @Parameter(
                    in = PATH,
                    name = "userId",
                    description = "Identificador único do usuário no sistema",
                    required = true,
                    examples = {
                            @ExampleObject(name = "userId", value = "e2182fd0-ad47-494e-b247-04fa842b1218"),
                    }
            )
    })
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @DeleteMapping("/{userId}")
    public ResponseEntity<DeleteUserResponseDTO> deleteUser(@PathVariable("userId") UUID userId) {
        logger.info("init deleteUser {}", userId);
        UUID currentUserId = authenticationCurrentUserService.getCurrentUser().getUserId();
        boolean pathRequestUserIdIsNotTheSameTheCurrentUserID = !userId.equals(currentUserId);
        SimpleGrantedAuthority roleAdmin = new SimpleGrantedAuthority("ROLE_ADMIN");
        SimpleGrantedAuthority roleUser = new SimpleGrantedAuthority("ROLE_USER");
        boolean isNotAdminOrUser = authenticationCurrentUserService.getCurrentUser().getAuthorities()
                .stream()
                .noneMatch(auth -> auth.equals(roleAdmin) || auth.equals(roleUser));
        boolean isUser = authenticationCurrentUserService.getCurrentUser().getAuthorities()
                .stream()
                .anyMatch(auth -> auth.equals(roleUser));
        if(pathRequestUserIdIsNotTheSameTheCurrentUserID && isUser || isNotAdminOrUser) {
            logger.info("init deleteUser {}", userId);
            throw new AccessDeniedException("Forbidden");
        }

        userService.delete(userService.findbyId(userId).get());
        DeleteUserResponseDTO deleteUserResponseDTO = new DeleteUserResponseDTO("User deleted successfully.");
        logger.info("end deleteUser");
        return status(OK).body(deleteUserResponseDTO);
    }

    @Operation(
            summary = "Atualizar dados do usuário",
            description =
                    """
                    Permite que um usuário atualize seus próprios dados pessoais,
                    especificamente nome completo e número de telefone.
                    
                    Requer autenticação prévia. O usuário só pode atualizar seus 
                    próprios dados - não é permitido atualizar dados de outros usuários, 
                    mesmo para administradores.
                    
                    Apenas os campos nome completo e telefone podem ser atualizados 
                    através deste endpoint.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Dados do usuário atualizados com sucesso.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UserModel.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos na requisição",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description =
                            """
                            Token inválido ou usuário não autenticado.
                            """,
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description =
                            """
                            Acesso negado. Usuário tentando atualizar dados de outro usuário.
                            """,
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description =
                            """
                            Usuário não encontrado para o identificador informado.
                            """,
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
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
                    in = HEADER,
                    name = "token",
                    description =
                            """
                            Token de autenticação Bearer JWT para autorizar o acesso ao endpoint.
                            
                            Formato: 'Bearer {token}'
                            
                            O token deve ser válido e não expirado. Contém as informações de 
                            autenticação e autorização do usuário, incluindo roles e permissões.
                            """,
                    required = true,
                    examples = {
                            @ExampleObject(
                                    name = "Token Bearer",
                                    value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"
                            )
                    }
            ),
            @Parameter(
                    in = PATH,
                    name = "userId",
                    description = "Identificador único do usuário a ser atualizado",
                    required = true,
                    examples = {
                            @ExampleObject(name = "userId", value = "e2182fd0-ad47-494e-b247-04fa842b1218")
                    }
            )
    })
    @PutMapping("/{userId}")
    public ResponseEntity<Object> updateUser(
            @PathVariable("userId") UUID userId,
            @RequestBody
            @Validated(UserRecordDto.UserView.UserPut.class)
            @JsonView(UserRecordDto.UserView.UserPut.class)
            UserRecordDto userRecordDto
    ) {
        UUID currentUserId = authenticationCurrentUserService.getCurrentUser().getUserId();
        boolean isAdmin = authenticationCurrentUserService.getCurrentUser().getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        if(!userId.equals(currentUserId) || !isAdmin) {
            throw new AccessDeniedException("Forbidden");
        }
        logger.debug("UPDATE updateUser userId received {} ", userId);
        UserModel userModel = userService.updateUser(userRecordDto, userService.findbyId(userId).get());
        logger.info("UPDATED updateUser userId received {} ", userId);
        return status(OK).body(userModel);
    }

    @Operation(
            summary = "Atualizar senha do usuário",
            description =
                    """
                    Permite que um usuário atualize sua própria senha fornecendo 
                    a senha atual e a nova senha.
                    
                    Requer autenticação prévia. O usuário deve fornecer sua senha 
                    atual para validação antes de definir a nova senha.
                    
                    A operação valida se a senha atual fornecida confere com a 
                    senha armazenada no sistema antes de realizar a atualização.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Senha atualizada com sucesso.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(example = "{ \"message\": \"Password updated successfully\" }")
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description =
                            """
                            Token inválido ou usuário não autenticado.
                            """,
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description =
                            """
                            Usuário não autorizado. Ocorre quando o solicitante não é ADMIN ou
                            não é o proprietário da conta a ser removida.
                            """,
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description =
                            """
                            Usuário não encontrado para o identificador informado.
                            """,
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Senha informada está incorreta",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos na requisição ou nova senha não atende aos critérios",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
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
                    in = HEADER,
                    name = "token",
                    description =
                            """
                            Token de autenticação Bearer JWT para autorizar o acesso ao endpoint.
                            
                            Formato: 'Bearer {token}'
                            
                            O token deve ser válido e não expirado. Contém as informações de 
                            autenticação e autorização do usuário, incluindo roles e permissões.
                            """,
                    required = true,
                    examples = {
                            @ExampleObject(
                                    name = "Token Bearer",
                                    value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"
                            )
                    }
            ),
            @Parameter(
                    in = PATH,
                    name = "userId",
                    description = "Identificador único do usuário que terá a senha atualizada",
                    required = true,
                    examples = {
                            @ExampleObject(name = "userId", value = "e2182fd0-ad47-494e-b247-04fa842b1218")
                    }
            )
    })
    @PutMapping("/{userId}/password")
    public ResponseEntity<Object> updatePassword(
            @PathVariable("userId") UUID userId,
            @RequestBody
            @Validated(UserRecordDto.UserView.PasswordPut.class)
            @JsonView(UserRecordDto.UserView.PasswordPut.class)
            UserRecordDto userRecordDto
    ) {
        UUID currentUserId = authenticationCurrentUserService.getCurrentUser().getUserId();
        boolean isAdmin = authenticationCurrentUserService.getCurrentUser().getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

        if(!userId.equals(currentUserId) || !isAdmin) {
            throw new AccessDeniedException("Forbidden");
        }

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

    @Operation(
            summary = "Atualizar imagem do usuário",
            description =
                    """
                    Permite que um usuário atualize sua foto de perfil fornecendo 
                    a URL da nova imagem.
                    
                    Requer autenticação prévia. A URL da imagem deve ser válida 
                    e o usuário deve existir no sistema.
                    
                    Retorna os dados completos do usuário após a atualização 
                    da imagem.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Imagem do usuário atualizada com sucesso.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UserModel.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "URL da imagem inválida ou dados malformados na requisição",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description =
                            """
                            Token inválido ou usuário não autenticado.
                            """,
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "403",
                    description =
                            """
                            Usuário não autorizado. Ocorre quando o solicitante não é ADMIN ou
                            não é o proprietário da conta a ser removida.
                            """,
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description =
                            """
                            Usuário não encontrado para o identificador informado.
                            """,
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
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
                    in = HEADER,
                    name = "token",
                    description =
                            """
                            Token de autenticação Bearer JWT para autorizar o acesso ao endpoint.
                            
                            Formato: 'Bearer {token}'
                            
                            O token deve ser válido e não expirado. Contém as informações de 
                            autenticação e autorização do usuário, incluindo roles e permissões.
                            """,
                    required = true,
                    examples = {
                            @ExampleObject(
                                    name = "Token Bearer",
                                    value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"
                            )
                    }
            ),
            @Parameter(
                    in = PATH,
                    name = "userId",
                    description = "Identificador único do usuário que terá a imagem atualizada",
                    required = true,
                    examples = {
                            @ExampleObject(name = "userId", value = "e2182fd0-ad47-494e-b247-04fa842b1218")
                    }
            )
    })
    @PutMapping("/{userId}/image")
    public ResponseEntity<Object> updateImage(
            @PathVariable("userId") UUID userId,
            @RequestBody
            @Validated(UserRecordDto.UserView.ImagePut.class)
            @JsonView(UserRecordDto.UserView.ImagePut.class)
            UserRecordDto userRecordDto
    ) {

        UUID currentUserId = authenticationCurrentUserService.getCurrentUser().getUserId();
        boolean isAdmin = authenticationCurrentUserService.getCurrentUser()
                .getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        if(!userId.equals(currentUserId) || !isAdmin) {
            throw new AccessDeniedException("Forbidden");
        }

        logger.debug("UPDATE imageUser userRecordDto received {} ", userRecordDto);
        Optional<UserModel> userModelOp = userService.findbyId(userId);
        UserModel userModel = userService.updateImage(userRecordDto, userModelOp.get());
        logger.info("UPDATED imagedUser userId received {} ", userId);
        return status(OK).body(userModel);
    }

}