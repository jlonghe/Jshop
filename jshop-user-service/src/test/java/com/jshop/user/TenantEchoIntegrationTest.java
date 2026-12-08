package com.jshop.user;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TenantEchoIntegrationTest {

    @Autowired
    private Environment environment;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Test
    void echoesTenantFromHeader() throws Exception {
        HttpResponse<String> response = get("/api/v1/tenant/echo", "tenant-a");

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"tenantId\":\"tenant-a\"");
    }

    @Test
    void rejectsMissingTenantHeader() throws Exception {
        HttpResponse<String> response = get("/api/v1/tenant/echo", null);

        assertThat(response.statusCode()).isEqualTo(400);
    }

    @Test
    void leavesActuatorHealthOpen() throws Exception {
        HttpResponse<String> response = get("/actuator/health", null);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"status\":\"UP\"");
    }

    private HttpResponse<String> get(String path, String tenantId) throws Exception {
        String port = environment.getProperty("local.server.port");
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .GET();
        if (tenantId != null) {
            builder.header("X-Tenant-Id", tenantId);
        }
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
