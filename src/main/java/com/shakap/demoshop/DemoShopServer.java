package com.shakap.demoshop;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.Executors;

/**
 * DemoShop: a small static e-commerce app (login, search, cart, checkout) that the test suite runs against.
 * Uses only the JDK's built-in HTTP server so it starts in well under a second with no extra dependencies.
 *
 * Run:  mvn compile exec:java           (port 8085)
 *       mvn compile exec:java -Dport=9000
 */
public final class DemoShopServer {

    public static final int DEFAULT_PORT = 8085;
    private static final String ROOT = "/demoshop";
    private static final Map<String, String> TYPES = Map.of(
            "html", "text/html; charset=utf-8",
            "js", "application/javascript; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "svg", "image/svg+xml",
            "json", "application/json; charset=utf-8");

    private final HttpServer server;

    public DemoShopServer(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newFixedThreadPool(16));
        server.createContext("/health", ex -> send(ex, 200, "application/json", "{\"status\":\"UP\"}".getBytes(StandardCharsets.UTF_8)));
        server.createContext("/", this::serveStatic);
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }

    public int port() {
        return server.getAddress().getPort();
    }

    private void serveStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/") || path.isEmpty()) {
            path = "/index.html";
        }
        if (path.contains("..")) {
            send(ex, 400, "text/plain", "Bad path".getBytes(StandardCharsets.UTF_8));
            return;
        }
        try (InputStream in = DemoShopServer.class.getResourceAsStream(ROOT + path)) {
            if (in == null) {
                send(ex, 404, "text/html; charset=utf-8", "<h1>404 - Not found</h1>".getBytes(StandardCharsets.UTF_8));
                return;
            }
            String ext = path.substring(path.lastIndexOf('.') + 1);
            send(ex, 200, TYPES.getOrDefault(ext, "application/octet-stream"), in.readAllBytes());
        }
    }

    private static void send(HttpExchange ex, int status, String type, byte[] body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, body.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(body);
        }
    }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getProperty("port", System.getenv().getOrDefault("PORT", String.valueOf(DEFAULT_PORT))));
        DemoShopServer app = new DemoShopServer(port);
        app.start();
        System.out.println("DemoShop running at http://localhost:" + app.port() + "  (Ctrl+C to stop)");
        System.out.println("Login: demo_user / Passw0rd!");
    }
}
