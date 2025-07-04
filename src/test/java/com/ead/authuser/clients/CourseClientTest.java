package com.ead.authuser.clients;

import com.ead.authuser.dto.CourseRecordDto;
import com.ead.authuser.utils.ResourceUtils;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;

import java.util.UUID;

import static com.ead.authuser.utils.ResourceUtils.getContentFromResource;
import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static java.util.UUID.fromString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseClientTest {

    private static WireMockServer wireMockServer;

    @Mock
    private RestClient.Builder restClientBuilder;

    private static final String ALL_STUDENT_COURSES_RESPONSE_BODY_200_OK = getContentFromResource("/course_service_response_body_json/correct/AllStudentCoursers_OK.json");

    private CourseClient courseClient;
    private static final String USER_TOKEN = "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJlNDI1OGYxNy00MjU5LTRkZjYtODEwYS05NjcwMjUxNzVmZDgiLCJyb2xlcyI6IlJPTEVfSU5TVFJVQ1RPUixST0xFX1VTRVIiLCJpYXQiOjE3NTA2NDIzMTUsImV4cCI6MTc1MDY1NjcxNX0.RbW5-AfSwamI8CHZEY7YRDll-kkyXTv9vTUir8f9nMA6QDn17q5mvU_bNLtkTc9-VWQY9exhs3E2mTNNjvKUGw";

    // OPÇÃO A: Setup uma vez para toda a classe
    @BeforeAll
    static void setUpClass() {
        wireMockServer = new WireMockServer(WireMockConfiguration.options()
                .port(8082)
                .notifier(new com.github.tomakehurst.wiremock.common.ConsoleNotifier(false)));
        wireMockServer.start();
    }

    @AfterAll
    static void tearDownClass() {
        if (wireMockServer != null && wireMockServer.isRunning()) {
            wireMockServer.stop();
        }
    }

    @BeforeEach
    void setUp() {
        // Reset apenas os stubs, mantém o servidor rodando
        wireMockServer.resetAll();

        configureFor("localhost", 8082);

        String baseUrl = "http://localhost:8082";

        RestClient restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();

        when(restClientBuilder.build()).thenReturn(restClient);

        courseClient = new CourseClient(restClientBuilder);
        ReflectionTestUtils.setField(courseClient, "baseUrlCourse", baseUrl);
    }

    @AfterEach
    void tearDown() {
        // Limpa apenas os stubs entre testes
        wireMockServer.resetAll();
    }

    @Test
    @DisplayName("Should return all user courses")
    void shouldListAllUserCourses() {
        // Given
        UUID userId = fromString("e1b6f1b8-c25d-40a1-9460-8c510cc478fa");
        Pageable pageable = PageRequest.of(0, 10);
        String expectedPath = "/courses?userId=" + userId + "&page=0&size=10&sort=UNSORTED";

        stubFor(get(urlEqualTo(expectedPath))
                .withHeader("Authorization", equalTo("Bearer " + USER_TOKEN))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(ALL_STUDENT_COURSES_RESPONSE_BODY_200_OK)));
        // When
        Page<CourseRecordDto> result = courseClient.getAllCoursesByUser(userId, pageable, "Bearer " + USER_TOKEN);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getContent().size());

        verify(getRequestedFor(urlEqualTo(expectedPath))
                .withHeader("Authorization", equalTo("Bearer " + USER_TOKEN)));
    }

    @Test
    @DisplayName("Should thrown AccessDeniedException when course api response have status 403 FORBIDDEN")
    void shouldThrownAccessDeniedException() {

        // Given
        UUID userId = fromString("e1b6f1b8-c25d-40a1-9460-8c510cc478fa");
        Pageable pageable = PageRequest.of(0, 10);
        String expectedPath = "/courses?userId=" + userId + "&page=0&size=10&sort=UNSORTED";

        stubFor(get(urlEqualTo(expectedPath))
                .withHeader("Authorization", equalTo("Bearer " + USER_TOKEN))
                .willReturn(aResponse()
                        .withStatus(403)
                        .withHeader("Content-Type", "application/json")));
        // When
        AccessDeniedException accessDeniedException = assertThrows(AccessDeniedException.class, () -> courseClient.getAllCoursesByUser(userId, pageable, "Bearer " + USER_TOKEN));

        // Then
        assertEquals("Forbidden", accessDeniedException.getMessage());
    }



}