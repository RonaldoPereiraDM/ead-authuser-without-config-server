package com.ead.authuser.controller;

import com.ead.authuser.clients.CourseClient;
import com.ead.authuser.clients.dto.response.ResponsePageCourseDto;
import com.ead.authuser.configs.security.AuthenticationCurrentUserService;
import com.ead.authuser.configs.security.UserDetailsImpl;
import com.ead.authuser.dto.CourseRecordDto;
import com.ead.authuser.exception.ErrorRecordResponse;
import com.ead.authuser.service.UserService;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static com.ead.authuser.clients.dto.response.ResponsePageCourseDto.fromPage;
import static io.swagger.v3.oas.annotations.enums.ParameterIn.*;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.ResponseEntity.status;

@RestController
@Tag(name = "UserCourseController", description = "API para mostrar os cursos em que o aluno está inscrito")
@SecurityRequirement(name = "Bearer Authentication")
public class UserCourseController {

    private final UserService userService;
    private final CourseClient courseClient;
    private final AuthenticationCurrentUserService authenticationCurrentUserService;

    public UserCourseController(
            UserService userService,
            CourseClient courseClient,
            AuthenticationCurrentUserService authenticationCurrentUserService) {
        this.userService = userService;
        this.courseClient = courseClient;
        this.authenticationCurrentUserService = authenticationCurrentUserService;
    }

    @Operation(
            summary = "Buscar cursos do usuário",
            description =
                    """
                            Retorna todos os cursos em que o usuário está matriculado ou inscrito.
                            
                            Inclui informações detalhadas de cada curso como nome, descrição, 
                            status da matrícula e datas de criação. Suporta paginação e ordenação
                            para melhor performance.
                            
                            O usuário só pode consultar seus próprios cursos, exceto administradores
                            que podem consultar cursos de qualquer usuário.
                            """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de cursos do usuário retornada com sucesso",
                    content = @Content(
                            schema = @Schema(implementation = ResponsePageCourseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos na requisição ou parâmetros mal informados",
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
                            - Usuário comum tenta consultar cursos de outro usuário
                            - Apenas o próprio usuário ou administradores podem consultar os cursos
                            """,
                    content = @Content(schema = @Schema(implementation = ErrorRecordResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado para o identificador informado",
                    content = @Content(schema = @Schema(implementation = ErrorRecordResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do sistema ou falha na comunicação com serviço de cursos",
                    content = @Content(schema = @Schema(implementation = ErrorRecordResponse.class))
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
                    in = PATH,
                    name = "userId",
                    description = "Identificador único do usuário cujos cursos serão consultados",
                    required = true,
                    examples = {
                            @ExampleObject(name = "UUID do usuário", value = "28a0cf7e-9f79-49a5-9673-951ddcccebb5")
                    }
            ),
            @Parameter(
                    in = QUERY,
                    name = "page",
                    description = "Número da página desejada na paginação (zero-based, começa em 0)",
                    required = false,
                    examples = {
                            @ExampleObject(name = "Primeira página", value = "0"),
                            @ExampleObject(name = "Segunda página", value = "1"),
                            @ExampleObject(name = "Terceira página", value = "2")
                    }
            ),
            @Parameter(
                    in = QUERY,
                    name = "size",
                    description = "Quantidade de cursos por página (padrão: 20, máximo: 100)",
                    required = false,
                    examples = {
                            @ExampleObject(name = "10 cursos por página", value = "10"),
                            @ExampleObject(name = "20 cursos por página", value = "20"),
                            @ExampleObject(name = "50 cursos por página", value = "50")
                    }
            ),
            @Parameter(
                    in = QUERY,
                    name = "sort",
                    description = """
                            Ordenação dos resultados no formato: 'campo,direção'.
                            
                            Campos disponíveis: courseId, courseName, creationDate
                            Direções: asc (crescente), desc (decrescente)
                            
                            Exemplos: 'courseName,asc' ou 'creationDate,desc'
                            """,
                    required = false,
                    examples = {
                            @ExampleObject(name = "Mais recentes primeiro", value = "creationDate,desc"),
                            @ExampleObject(name = "Mais antigos primeiro", value = "creationDate,asc"),
                    }
            )
    })
    @PreAuthorize("hasAnyRole('STUDANT', 'ADMIN')")
    @GetMapping("users/{userId}/courses")
    public ResponseEntity<ResponsePageCourseDto> getAllCoursesByUser(
            @Parameter(hidden = true)
            @PageableDefault(sort = "courseId", direction = Sort.Direction.ASC) Pageable peageble,
            @PathVariable("userId") UUID userId,
            @RequestHeader("Authorization") String token
    ) {
        UserDetailsImpl userDetails = authenticationCurrentUserService.getCurrentUser();
        SimpleGrantedAuthority roleInstructor = new SimpleGrantedAuthority("ROLE_ADMIN");
        if (userDetails.getUserId().equals(userId) || userDetails.getAuthorities().contains(roleInstructor)) {
            userService.findbyId(userId);
            Page<CourseRecordDto> allCoursesByUser = courseClient.getAllCoursesByUser(userId, peageble, token);
            return status(OK).body(fromPage(allCoursesByUser));
        } else {
            throw new AccessDeniedException("Forbidden");
        }
    }

}