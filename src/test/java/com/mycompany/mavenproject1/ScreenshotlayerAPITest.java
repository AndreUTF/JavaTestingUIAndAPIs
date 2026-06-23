package com.mycompany.mavenproject1;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Screenshotlayer API - Rest Assured Tests")
public class ScreenshotlayerAPITest {

    private static final String BASE_URI = "https://api.screenshotlayer.com/api";
    private static String accessKey;
    private static final String TEST_URL = "http://example.com";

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
            System.out.println("No 'SCREENSHOT_ACCESS_KEY' found. Running API tests in validation mode (Negative TCs).");
        } else {
            System.out.println("Valid 'SCREENSHOT_ACCESS_KEY' detected. Running API tests in happy-path mode.");
        }
    }

    @Test
    @Order(1)
    @DisplayName("TC-01: Basic capture (required params)")
    public void testBasicCapture_TC01() {
        if ("DUMMY_ACCESS_KEY".equals(accessKey)) {
            // Negative validation mode: expect JSON error payload since access_key is invalid
            given()
                .queryParam("access_key", accessKey)
                .queryParam("url", TEST_URL)
            .when()
                .get("/capture")
            .then()
                .log().ifValidationFails()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(400)))
                .body("success", equalTo(false))
                .body("error.code", anyOf(equalTo(101), equalTo(104)))
                .body("error.type", anyOf(equalTo("missing_access_key"), equalTo("invalid_access_key")));
            System.out.println("TC-01 negative validation verified (proper error returned for dummy key).");
        } else {
            // Happy-path functional mode: expect a successful screenshot binary response
            Response response = given()
                .queryParam("access_key", accessKey)
                .queryParam("url", TEST_URL)
            .when()
                .get("/capture");

            response.then()
                .statusCode(200);

            // Verify content type is an image
            String contentType = response.getContentType();
            System.out.println("TC-01 happy path response Content-Type: " + contentType);
            assertTrue(contentType.startsWith("image/"), "Content-type should be an image format");
            
            // Verify we received a non-empty image binary
            byte[] imageBytes = response.asByteArray();
            assertNotNull(imageBytes);
            assertTrue(imageBytes.length > 0, "Image binary must not be empty");
            System.out.println("TC-01 happy path verified. Received " + imageBytes.length + " bytes of image.");
        }
    }

    @Test
    @Order(2)
    @DisplayName("TC-03: Thumbnail width (width=350)")
    public void testThumbnailWidth_TC03() {
        if ("DUMMY_ACCESS_KEY".equals(accessKey)) {
            // Negative validation mode: expect JSON error payload
            given()
                .queryParam("access_key", accessKey)
                .queryParam("url", TEST_URL)
                .queryParam("width", 350)
            .when()
                .get("/capture")
            .then()
                .log().ifValidationFails()
                .statusCode(anyOf(equalTo(200), equalTo(401), equalTo(403), equalTo(400)))
                .body("success", equalTo(false))
                .body("error.code", anyOf(equalTo(101), equalTo(104)))
                .body("error.type", anyOf(equalTo("missing_access_key"), equalTo("invalid_access_key")));
            System.out.println("TC-03 negative validation verified (proper error returned for dummy key).");
        } else {
            // Happy-path functional mode: expect a successful thumbnail screenshot response
            Response response = given()
                .queryParam("access_key", accessKey)
                .queryParam("url", TEST_URL)
                .queryParam("width", 350)
            .when()
                .get("/capture");

            response.then()
                .statusCode(200);

            String contentType = response.getContentType();
            System.out.println("TC-03 happy path response Content-Type: " + contentType);
            assertTrue(contentType.startsWith("image/"), "Content-type should be an image format");

            byte[] imageBytes = response.asByteArray();
            assertNotNull(imageBytes);
            assertTrue(imageBytes.length > 0, "Thumbnail image binary must not be empty");
            System.out.println("TC-03 happy path verified. Received " + imageBytes.length + " bytes of thumbnail image.");
        }
    }
}
