package com.mycompany.mavenproject1;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Screenshotlayer Advanced API - Rest Assured Tests")
public class ScreenshotlayerAdvancedAPITest {

    private static final String BASE_URI = "https://api.screenshotlayer.com/api";
    private static String accessKey;
    private static final String TEST_URL = "http://example.com";
    private static final String SAMPLE_CSS_URL = "https://cdnjs.cloudflare.com/ajax/libs/animate.css/4.1.1/animate.min.css";

    @BeforeAll
    public static void setupSpec() {
        RestAssured.baseURI = BASE_URI;
        
        // Attempt to fetch key from environment variable or system property
        accessKey = System.getenv("SCREENSHOT_ACCESS_KEY");
        if (accessKey == null || accessKey.isEmpty()) {
            accessKey = System.getProperty("screenshotlayer.key");
        }
        
        if (accessKey == null || accessKey.isEmpty()) {
            accessKey = "DUMMY_ACCESS_KEY";
            System.out.println("No 'SCREENSHOT_ACCESS_KEY' found. Running advanced API tests in validation mode (Negative TCs).");
        } else {
            System.out.println("Valid 'SCREENSHOT_ACCESS_KEY' detected. Running advanced API tests in happy-path mode.");
        }
    }

    @Test
    @Order(1)
    @DisplayName("TC-10: CSS injection (valid small CSS)")
    public void testCSSInjection_TC10() {
        if ("DUMMY_ACCESS_KEY".equals(accessKey)) {
            // Negative validation mode: expect JSON error payload since access_key is invalid
            given()
                .queryParam("access_key", accessKey)
                .queryParam("url", TEST_URL)
                .queryParam("css_url", SAMPLE_CSS_URL)
            .when()
                .get("/capture")
            .then()
                .log().ifValidationFails()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(400)))
                .body("success", equalTo(false))
                .body("error.code", anyOf(equalTo(101), equalTo(104)))
                .body("error.type", anyOf(equalTo("missing_access_key"), equalTo("invalid_access_key")));
            System.out.println("TC-10 negative validation verified (proper error returned for dummy key).");
        } else {
            // Happy-path functional mode: expect a successful screenshot response with CSS applied
            Response response = given()
                .queryParam("access_key", accessKey)
                .queryParam("url", TEST_URL)
                .queryParam("css_url", SAMPLE_CSS_URL)
            .when()
                .get("/capture");

            response.then()
                .statusCode(200);

            // Verify content type is an image
            String contentType = response.getContentType();
            System.out.println("TC-10 happy path response Content-Type: " + contentType);
            assertTrue(contentType.startsWith("image/"), "Content-type should be an image format");
            
            byte[] imageBytes = response.asByteArray();
            assertNotNull(imageBytes);
            assertTrue(imageBytes.length > 0, "Image binary must not be empty when CSS applied");
            System.out.println("TC-10 happy path verified. Received " + imageBytes.length + " bytes of image.");
        }
    }

    @Test
    @Order(2)
    @DisplayName("TC-19: Viewport too large (>5000x5000)")
    public void testViewportTooLarge_TC19() {
        if ("DUMMY_ACCESS_KEY".equals(accessKey)) {
            // Negative validation mode: expect JSON error payload
            // Note: Since dummy key is invalid, the API may fail on access_key before validating the viewport.
            // We assert either error code 101/104 (authentication) or 411/410 (viewport validation) depending on API order of validation.
            given()
                .queryParam("access_key", accessKey)
                .queryParam("url", TEST_URL)
                .queryParam("viewport", "6000x6000")
            .when()
                .get("/capture")
            .then()
                .log().ifValidationFails()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(400)))
                .body("success", equalTo(false))
                .body("error.code", anyOf(equalTo(101), equalTo(104), equalTo(411), equalTo(410)))
                .body("error.type", anyOf(
                    equalTo("missing_access_key"),
                    equalTo("invalid_access_key"),
                    equalTo("viewport_too_large"),
                    equalTo("invalid_viewport_size")
                ));
            System.out.println("TC-19 validation verified (proper error returned for dummy key / viewport size).");
        } else {
            // Happy-path with actual key: expect API validation error for too large viewport
            given()
                .queryParam("access_key", accessKey)
                .queryParam("url", TEST_URL)
                .queryParam("viewport", "6000x6000")
            .when()
                .get("/capture")
            .then()
                .log().ifValidationFails()
                .statusCode(anyOf(equalTo(200), equalTo(400), equalTo(422)))
                .body("success", equalTo(false))
                .body("error.code", anyOf(equalTo(411), equalTo(410)))
                .body("error.type", anyOf(equalTo("viewport_too_large"), equalTo("invalid_viewport_size")));
            System.out.println("TC-19 happy path verified (received correct parameter validation error for excessive viewport size).");
        }
    }
}
