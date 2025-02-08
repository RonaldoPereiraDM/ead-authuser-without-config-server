package com.ead.authuser.clients;


import com.ead.authuser.dto.CourseRecordDto;
import com.ead.authuser.dto.ResponsePageDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.ws.rs.ForbiddenException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.FORBIDDEN;

@Component
public class CourseClient {

    private Logger logger = LogManager.getLogger(CourseClient.class);

    @Value("${ead.api.url.course}")
    private String baseUrlCourse;

    private final RestClient restClient;

    public CourseClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    @Retry(name = "retryInstance", fallbackMethod = "retryFallback")
    @CircuitBreaker(name = "circuitbreakerInstance", fallbackMethod = "circuitBreakerFallback")
    public Page<CourseRecordDto> getAllCoursesByUser(UUID userId, Pageable pageable, String token) {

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
                    .header("Authorization", token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<ResponsePageDto<CourseRecordDto>>() {});

        } catch (HttpStatusCodeException e) {
            logger.error("Error Request RestClient with status: {}, cause: {}", e.getStatusCode(), e.getMessage());
            switch (e.getStatusCode()) {
                case FORBIDDEN -> throw new AccessDeniedException("Forbidden");
                default -> throw new RuntimeException("Error Request RestClient", e);
            }
        } catch (RestClientException e) {
            logger.error("Error Request RestClient with cause: {}", e.getMessage());
            throw new RuntimeException("Error Request RestClient", e);
        }
    }

    public Page<CourseRecordDto> retryFallback(UUID userId, Pageable pageable, Throwable throwable) {
        logger.error("Inside retry retryfallback: cause {}", throwable.toString());
        List<CourseRecordDto> searchResults = new ArrayList<>();
        return new PageImpl<>(searchResults);
    }

    public Page<CourseRecordDto> circuitBreakerFallback(UUID userId, Pageable pageable, Throwable throwable) {
        logger.error("Inside circuit breaker fallback: cause {}", throwable.getMessage());
        List<CourseRecordDto> searchResults = new ArrayList<>();
        return new PageImpl<>(searchResults);
    }

}