package training.demo;
 
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
 
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
 
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
 
public class rest_api_demotest {
 
    @BeforeClass
    public void setup() {
        // Use HTTP to avoid TLS/SSL handshake issues in restricted environments
        RestAssured.baseURI = "http://jsonplaceholder.typicode.com";
        // If you must use HTTPS, uncomment the next line (test-only!):
        // RestAssured.useRelaxedHTTPSValidation();
    }
 
    @Test
    public void getSinglePost_shouldReturn200() {
        given()
            .log().all()
        .when()
            .get("/posts/1")
        .then()
            .log().all()
            .statusCode(200)
            .body("id", equalTo(1))
            .body("userId", notNullValue())
            .header("Content-Type", containsString("application/json"));
    }
 
    @Test
    public void createPost_shouldReturn201() {
        // Using a normal Java string (works on Java 8/11+). No text blocks.
        String payload = "{"
                + "\"title\":\"foo\","
                + "\"body\":\"bar\","
                + "\"userId\":1"
                + "}";
 
        given()
            .contentType(ContentType.JSON)   // sets Content-Type: application/json
            .body(payload)
            .log().all()
        .when()
            .post("/posts")
        .then()
            .log().all()
            .statusCode(201)                 // JSONPlaceholder returns 201 for POST /posts
            .body("title", equalTo("foo"))
            .body("body", equalTo("bar"))
            .body("userId", equalTo(1))
            .body("id", notNullValue())      // mock service returns an id
            .header("Content-Type", containsString("application/json"));
    }
}
 