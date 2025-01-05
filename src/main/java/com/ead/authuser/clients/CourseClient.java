package com.ead.authuser.clients;


import com.ead.authuser.configs.RestClientConfig;
import com.ead.authuser.configs.annotations.Monitored;
import com.ead.authuser.dto.CourseRecordDto;
import com.ead.authuser.dto.ResponsePageDto;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.lang.reflect.Type;
import java.util.UUID;

@Component
public class CourseClient {

    private Logger logger = LogManager.getLogger(CourseClient.class);

    @Value("${ead.api.url.course}")
    private String baseUrlCourse;

    private final RestClient restClient;

    public CourseClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    @Monitored
    public Page<CourseRecordDto> getAllCoursesByUser(UUID userId, Pageable pageable) {

        String pathParamUserId = "/courses?userId=" + userId.toString();
        String pageNumber = "&page=" + pageable.getPageNumber();
        String pageSize = "&size=" + pageable.getPageSize();
        String sort = "&sort=" + pageable.getSort().toString().replaceAll(": ", ",");

        String url = baseUrlCourse + pathParamUserId + pageNumber + pageSize + sort;

        logger.info("Request RestClient to retrieve courses by userId: {}", userId);
        logger.debug("Request URL: {}", url);

        try {
            return restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(new ParameterizedTypeReference<ResponsePageDto<CourseRecordDto>>() {});

        } catch (RestClientException e) {
            logger.error("Error Request RestClient with cause: {}", e.getMessage());
            throw new RuntimeException("Error Request RestClient", e);
        }
    }

    @Monitored
    public void deleteUserCourseInCourse(UUID userId) {
        String url = baseUrlCourse +  "/courses/users/" + userId;
        logger.debug("Request URL: {}", url);

        try {
            restClient.delete()
                    .uri(url)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            logger.error("Error Request RestClient with cause: {}", e.getMessage());
            throw new RuntimeException("Error Request DELETE RestClient", e);
        }

    }

}