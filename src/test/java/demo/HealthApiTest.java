package demo;

import com.sun.net.httpserver.HttpServer;
import io.qameta.allure.Allure;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

class HealthApiTest {
    private static HttpServer server;

    @BeforeAll
    static void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            try (exchange) {
                boolean health = exchange.getRequestURI().getPath().equals("/health");
                String json = health ? "{\"status\":\"ok\"}" : "{\"error\":\"not found\"}";
                byte[] body = json.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(health ? 200 : 404, body.length);
                exchange.getResponseBody().write(body);
            }
        });
        server.start();
    }

    @AfterAll
    static void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void healthReturnsOk() {
        Response response = Allure.step("Send GET /health", () ->
                given().baseUri("http://127.0.0.1").port(server.getAddress().getPort())
                        .filter(new AllureRestAssured())
                        .when().get("/health"));

        Allure.step("Verify HTTP 200 and status=ok", () -> {
            response.then().statusCode(200).body("status", equalTo("ok"));
        });
    }

    @Test
    void unknownPathReturnsNotFound() {
        Response response = Allure.step("Send GET /missing", () ->
                given().baseUri("http://127.0.0.1").port(server.getAddress().getPort())
                        .filter(new AllureRestAssured())
                        .when().get("/missing"));

        Allure.step("Verify HTTP 404 and error=not found", () -> {
            response.then().statusCode(404).body("error", equalTo("not found"));
        });
    }
}
