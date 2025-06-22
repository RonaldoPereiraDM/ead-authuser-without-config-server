package com.ead.authuser.dto;

import com.ead.authuser.models.UserModel;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ResponsePageUserDto {

    @ArraySchema(
            schema = @Schema(implementation = UserResponseDto.class),
            minItems = 0,
            maxItems = 10
    )
    @Schema(description = "Lista de usuários")
    @JsonProperty("content")
    private final List<UserResponseDto> content;
    @Schema(
            description = "Meta dados da paginação",
            implementation = Pagedata.class
    )
    @JsonProperty("page")
    private final Pagedata page;

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public ResponsePageUserDto(Page<UserModel> userModelPage
    ) {
        this.content = getContentFromModelList(userModelPage.stream().toList());
        this.page = new Pagedata(userModelPage);
    }

    public Pagedata getPage() {
        return page;
    }

    public List<UserResponseDto> getContent() {
        return content;
    }

    @Schema(
            description = "Detalhes da paginação."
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

        public Pagedata(Page<UserModel> userModelPage) {
            this.size = userModelPage.getSize();
            this.totalElements = userModelPage.getTotalElements();
            this.totalPages = userModelPage.getTotalPages();
            this.number = userModelPage.getNumber();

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

    private static List<UserResponseDto> getContentFromModelList(List<UserModel> userModelList) {
        return userModelList.stream().map(UserResponseDto::fromModel).toList();
    }
}