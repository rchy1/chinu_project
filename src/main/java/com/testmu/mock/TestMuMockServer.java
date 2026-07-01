package com.testmu.mock;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class TestMuMockServer {
    private HttpServer server;
    private final Map<String, String> users = new HashMap<>();
    private final Map<String, Session> sessions = new HashMap<>();
    private final Map<String, String> loginAttempts = new HashMap<>();
    private final Map<Integer, Item> items = new HashMap<>();
    private int requestCount = 0;

    public TestMuMockServer() {
        users.put("alice@example.com", "Password123!");
        users.put("admin@example.com", "AdminPass1!");
        items.put(1, new Item(1, "first item", 100));
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(4173), 0);
        server.createContext("/login", this::handleLoginPage);
        server.createContext("/dashboard", this::handleDashboardPage);
        server.createContext("/api/login", this::handleLoginApi);
        server.createContext("/api/forgot-password", this::handleForgotPassword);
        server.createContext("/api/dashboard", this::handleDashboardApi);
        server.createContext("/api/items", this::handleItemsApi);
        server.createContext("/api/test/reset-rate-limit", this::handleResetRateLimit);
        server.createContext("/api/test/reset-login-attempts", this::handleResetLoginAttempts);
        server.createContext("/api/test/expire-session", this::handleExpireSession);
        server.start();
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private void handleLoginPage(HttpExchange exchange) throws IOException {
        String html = "<html><body><form id='login-form'><input id='email' /><input id='password' type='password' /><button id='submit' type='button'>Login</button></form><script>document.getElementById('submit').addEventListener('click', async () => {const email = document.getElementById('email').value; const password = document.getElementById('password').value; const resp = await fetch('/api/login', {method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({email, password})}); const data = await resp.json(); document.body.innerText = JSON.stringify(data);});</script></body></html>";
        send(exchange, 200, html, "text/html; charset=utf-8");
    }

    private void handleDashboardPage(HttpExchange exchange) throws IOException {
        send(exchange, 200, "<html><body><h1 data-test-id='dashboard-title'>Dashboard</h1></body></html>", "text/html; charset=utf-8");
    }

    private void handleLoginApi(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            send(exchange, 405, "{\"error\":\"method not allowed\"}", "application/json");
            return;
        }
        Map<String, String> body = readJsonBody(exchange);
        String email = body.get("email");
        String password = body.get("password");
        String current = loginAttempts.getOrDefault(email, "0");
        if (Integer.parseInt(current) >= 5) {
            send(exchange, 429, "{\"error\":\"Account temporarily locked due to repeated invalid attempts\"}", "application/json");
            return;
        }
        if (!users.containsKey(email) || !users.get(email).equals(password)) {
            loginAttempts.put(email, String.valueOf(Integer.parseInt(current) + 1));
            send(exchange, 401, "{\"error\":\"Invalid credentials\"}", "application/json");
            return;
        }
        loginAttempts.put(email, "0");
        String token = Base64.getEncoder().encodeToString((email + ":" + System.currentTimeMillis()).getBytes(StandardCharsets.UTF_8));
        long expiry = System.currentTimeMillis() + 15 * 60 * 1000;
        sessions.put(token, new Session(email, expiry));
        send(exchange, 200, "{\"token\":\"" + token + "\",\"expiresAt\":" + expiry + ",\"role\":\"user\"}", "application/json");
    }

    private void handleForgotPassword(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            send(exchange, 405, "{\"error\":\"method not allowed\"}", "application/json");
            return;
        }
        Map<String, String> body = readJsonBody(exchange);
        String email = body.get("email");
        if (users.containsKey(email)) {
            send(exchange, 200, "{\"status\":\"reset email sent\"}", "application/json");
        } else {
            send(exchange, 404, "{\"error\":\"User not found\"}", "application/json");
        }
    }

    private void handleDashboardApi(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            send(exchange, 405, "{\"error\":\"method not allowed\"}", "application/json");
            return;
        }
        String auth = exchange.getRequestHeaders().getFirst("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            send(exchange, 401, "{\"error\":\"Session expired or unauthorized\"}", "application/json");
            return;
        }
        String token = auth.substring("Bearer ".length());
        Session session = sessions.get(token);
        if (session == null || session.expiresAt < System.currentTimeMillis()) {
            send(exchange, 401, "{\"error\":\"Session expired or unauthorized\"}", "application/json");
            return;
        }
        send(exchange, 200, "{\"widgets\":[\"tasks\",\"activity\"],\"canSeeAdminPanel\":false}", "application/json");
    }

    private void handleItemsApi(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if ("GET".equals(method)) {
            requestCount++;
            if (requestCount > 5) {
                send(exchange, 429, "{\"error\":\"Rate limit exceeded\"}", "application/json");
                return;
            }
            send(exchange, 200, items.values().toString(), "application/json");
            return;
        }
        if ("POST".equals(method)) {
            Map<String, String> body = readJsonBody(exchange);
            int id = Integer.parseInt(body.get("id"));
            String name = body.get("name");
            int value = Integer.parseInt(body.get("value"));
            items.put(id, new Item(id, name, value));
            send(exchange, 201, "{\"id\":" + id + ",\"name\":\"" + name + "\",\"value\":" + value + "}", "application/json");
            return;
        }
        if ("PUT".equals(method)) {
            String path = exchange.getRequestURI().getPath();
            int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
            Item item = items.get(id);
            if (item == null) {
                send(exchange, 404, "{\"error\":\"Item not found\"}", "application/json");
                return;
            }
            Map<String, String> body = readJsonBody(exchange);
            if (body.containsKey("value")) {
                item.value = Integer.parseInt(body.get("value"));
            }
            send(exchange, 200, "{\"id\":" + item.id + ",\"name\":\"" + item.name + "\",\"value\":" + item.value + "}", "application/json");
            return;
        }
        if ("DELETE".equals(method)) {
            String path = exchange.getRequestURI().getPath();
            int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
            items.remove(id);
            send(exchange, 204, "", "application/json");
            return;
        }
        send(exchange, 405, "{\"error\":\"method not allowed\"}", "application/json");
    }

    private void handleResetRateLimit(HttpExchange exchange) throws IOException {
        requestCount = 0;
        send(exchange, 200, "{\"status\":\"rate limit reset\"}", "application/json");
    }

    private void handleResetLoginAttempts(HttpExchange exchange) throws IOException {
        Map<String, String> body = readJsonBody(exchange);
        loginAttempts.put(body.get("email"), "0");
        send(exchange, 200, "{\"status\":\"login attempts reset\"}", "application/json");
    }

    private void handleExpireSession(HttpExchange exchange) throws IOException {
        Map<String, String> body = readJsonBody(exchange);
        String token = body.get("token");
        Session session = sessions.get(token);
        if (session != null) {
            session.expiresAt = System.currentTimeMillis() - 1000;
        }
        send(exchange, 200, "{\"status\":\"expired\"}", "application/json");
    }

    private Map<String, String> readJsonBody(HttpExchange exchange) throws IOException {
        InputStream input = exchange.getRequestBody();
        String payload = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        if (payload == null || payload.isBlank()) {
            return Collections.emptyMap();
        }
        Map<String, String> result = new HashMap<>();
        if (payload.startsWith("{")) {
            String cleaned = payload.substring(1, payload.length() - 1);
            for (String pair : cleaned.split(",")) {
                String[] parts = pair.split(":", 2);
                if (parts.length == 2) {
                    result.put(parts[0].replaceAll("\\\"", ""), parts[1].replaceAll("\\\"", ""));
                }
            }
        }
        return result;
    }

    private void send(HttpExchange exchange, int status, String body, String contentType) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static class Session {
        private final String email;
        private long expiresAt;
        private Session(String email, long expiresAt) {
            this.email = email;
            this.expiresAt = expiresAt;
        }
    }

    private static class Item {
        private final int id;
        private final String name;
        private int value;
        private Item(int id, String name, int value) {
            this.id = id;
            this.name = name;
            this.value = value;
        }
    }
}
