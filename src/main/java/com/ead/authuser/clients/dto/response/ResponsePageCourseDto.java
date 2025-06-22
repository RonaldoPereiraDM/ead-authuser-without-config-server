package com.ead.authuser.clients.dto.response;

import com.ead.authuser.dto.CourseRecordDto;
import com.ead.authuser.dto.UserResponseDto;
import com.ead.authuser.models.CourseModel;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.List;

@Schema(description = "Resposta paginada contendo lista de cursos do usuário")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResponsePageCourseDto {

    @ArraySchema(
            schema = @Schema(implementation = CourseRecordDto.class),
            minItems = 0,
            maxItems = 10
    )
    @Schema(description = "Lista de cursos do usuário")
    @JsonProperty("content")
    private final List<CourseRecordDto> content;

    @Schema(
            description = "Meta dados da paginação",
            implementation = Pagedata.class
    )
    @JsonProperty("page")
    private final Pagedata page;

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public ResponsePageCourseDto(Page<CourseModel> userModelPage
    ) {
        this.content = getContentFromModelList(userModelPage.stream().toList());
        this.page = new Pagedata(userModelPage);
    }

    public Pagedata getPage() {
        return page;
    }

    public List<CourseRecordDto> getContent() {
        return content;
    }

    @Schema(
            description = "Detalhes da paginação dos cursos"
    )
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Pagedata {

        @Schema(
                description = "Tamanho da página (quantidade de elementos por página).",
                example = "2"
        )
        @JsonProperty("size")
        private final int size;

        @JsonProperty("totalElements")
        @Schema(
                description = "Quantidade total de elementos disponíveis.",
                example = "20"
        )
        private final long totalElements;

        @Schema(
                description = "Número total de páginas.",
                example = "10"
        )
        @JsonProperty("totalPages")
        private final int totalPages;

        @Schema(
                description = "Número da página atual (começa em 0)",
                example = "0"
        )
        @JsonProperty("number")
        private final int number;

        public Pagedata(Page<CourseModel> courseModelPage) {
            this.size = courseModelPage.getSize();
            this.totalElements = courseModelPage.getTotalElements();
            this.totalPages = courseModelPage.getTotalPages();
            this.number = courseModelPage.getNumber();

        }

        public int getSize() {
            return size;
        }

        public long getTotalElements() {
            return totalElements;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public int getNumber() {
            return number;
        }
    }

    private static List<CourseRecordDto> getContentFromModelList(List<CourseModel> courseModelList) {
        return courseModelList.stream().map(CourseRecordDto::fromModel).toList();
    }

    public static ResponsePageCourseDto fromPage(Page<CourseRecordDto> allCoursesByUser) {
        List<CourseModel> content = allCoursesByUser.getContent().stream()
                .map(c -> new CourseModel(
                        c.name(),
                        c.description(),
                        c.courseStatus(),
                        c.courseLevel(),
                        c.userInstructor(),
                        c.imageUrl()
                )).toList();

        PageImpl<CourseModel> courseModelsPage = new PageImpl<>(
                content,
                allCoursesByUser.getPageable(),
                allCoursesByUser.getTotalElements()
        );

        return new ResponsePageCourseDto(courseModelsPage);
    }
}