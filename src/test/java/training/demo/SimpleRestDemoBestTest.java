package training.demo;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

/**
 * Simple end-to-end demo of GET/POST/PUT/PATCH/DELETE against JSONPlaceholder.
 * Uses HTTP to avoid SSL/TLS handshake issues in corporate/restricted networks.
 * If you need HTTPS, see the notes in @BeforeClass below.
 */
public class SimpleRestDemoBestTest {

    // Use HTTP to bypass TLS/SSL issues in restricted environments.
    // If you really need HTTPS, switch to: "https://jsonplaceholder.typicode.com"
    private static final String BASE_URL = "http://jsonplaceholder.typicode.com";

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = BASE_URL;

        // If you switch to HTTPS and face SSL handshake issues,
        // you can relax SSL validation for local testing (NOT for prod):
        // RestAssured.useRelaxedHTTPSValidation();

        // Auto-log request/response when an assertion fails
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    public void demo_GET() {
        System.out.println("===== GET Demo =====");
        Response response = RestAssured.get("/posts/1");

        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Content Type: " + response.getContentType());
        System.out.println("Response JSON:\n" + response.asPrettyString());

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getInt("id"), 1);
    }

    @Test
    public void demo_POST() {
        System.out.println("===== POST Demo =====");

        String requestBody = "{\n" +
                "  \"title\": \"REST Assured Demo\",\n" +
                "  \"body\": \"Hello Freshers! This is POST request\",\n" +
                "  \"userId\": 101\n" +
                "}";

        Response response = given()
                .contentType(ContentType.JSON)
                .body(requestBody)
            .when()
                .post("/posts");

        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response JSON:\n" + response.asPrettyString());

        // JSONPlaceholder returns 201 for POST /posts
        Assert.assertEquals(response.getStatusCode(), 201);
        Assert.assertEquals(response.jsonPath().getString("title"), "REST Assured Demo");
        Assert.assertEquals(response.jsonPath().getInt("userId"), 101);
    }

    @Test
    public void demo_PUT() {
        System.out.println("===== PUT Demo =====");

        String requestBody = "{\n" +
                "  \"id\": 1,\n" +
                "  \"title\": \"Updated Title\",\n" +
                "  \"body\": \"Updated body text\",\n" +
                "  \"userId\": 101\n" +
                "}";

        Response response = given()
                .contentType(ContentType.JSON)
                .body(requestBody)
            .when()
                .put("/posts/1");

        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response JSON:\n" + response.asPrettyString());

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getInt("id"), 1);
        Assert.assertEquals(response.jsonPath().getString("title"), "Updated Title");
    }

    @Test
    public void demo_PATCH() {
        System.out.println("===== PATCH Demo (Partial Update) =====");

        // We will update only one field: title
        String patchBody = "{\n" +
                "  \"title\": \"Partially Updated Title\"\n" +
                "}";

        Response response = given()
                .contentType(ContentType.JSON)
                .body(patchBody)
            .when()
                .patch("/posts/1");

        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response JSON:\n" + response.asPrettyString());

        // JSONPlaceholder returns 200 for PATCH /posts/1 and echoes the field(s) you send
        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getString("title"), "Partially Updated Title");

        // Optional: The mock may or may not include other fields; don't over-assert.
        // If you do assert, keep them flexible or presence-only checks.
        // Example presence-only:
        // Assert.assertNotNull(response.jsonPath().get("id"));
    }

    @Test
    public void demo_DELETE() {
        System.out.println("===== DELETE Demo =====");

        // Use relative path so baseURI is applied
        Response response = RestAssured.delete("/posts/1");

        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response Body:\n" + response.asPrettyString());

        // JSONPlaceholder returns 200 for DELETE
        Assert.assertEquals(response.getStatusCode(), 200);
    }
}