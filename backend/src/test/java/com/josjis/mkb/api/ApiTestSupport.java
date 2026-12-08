package com.josjis.mkb.api;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

/**
 * Dasar tes endpoint: menjalankan aplikasi sungguhan di port acak dan memanggilnya lewat RestClient.
 * Dipakai alih-alih MockMvc agar tidak bergantung pada paket auto-configure test yang berubah antarversi Boot.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
abstract class ApiTestSupport {

    @Value("${local.server.port}")
    private int port;

    record Res(int status, Object body) {
        @SuppressWarnings("unchecked")
        Map<String, Object> map() {
            return (Map<String, Object>) body;
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> list() {
            return (List<Map<String, Object>>) body;
        }

        long id() {
            return ((Number) map().get("id")).longValue();
        }
    }

    Res call(HttpMethod method, String path, String token, Object body) {
        RestClient client = RestClient.builder().baseUrl("http://localhost:" + port).build();
        RestClient.RequestBodySpec spec = client.method(method).uri(path);
        if (token != null) {
            spec.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            spec.contentType(MediaType.APPLICATION_JSON).body(body);
        }
        return spec.exchange((req, res) -> {
            Object parsed = null;
            try {
                parsed = res.bodyTo(Object.class);
            } catch (RuntimeException ignored) {
                // body kosong (mis. 204) atau bukan JSON
            }
            return new Res(res.getStatusCode().value(), parsed);
        });
    }

    Res get(String path, String token) {
        return call(HttpMethod.GET, path, token, null);
    }

    Res post(String path, String token, Object body) {
        return call(HttpMethod.POST, path, token, body);
    }

    Res put(String path, String token, Object body) {
        return call(HttpMethod.PUT, path, token, body);
    }

    Res delete(String path, String token) {
        return call(HttpMethod.DELETE, path, token, null);
    }

    String login(String username, String password) {
        Res r = post("/api/auth/login", null, Map.of("username", username, "password", password));
        if (r.status() != 200) {
            throw new IllegalStateException("Login gagal untuk " + username + ": " + r.status());
        }
        return (String) r.map().get("token");
    }
}
