import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class Server {

    private static final int PORT = 8080;
    private static final DatabaseManager db = new DatabaseManager();

    public static void main(String[] args) throws IOException {
        
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // API Context
        server.createContext("/api/students", new StudentApiHandler());

        // Static Files Context (Catch-all for "/")
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null); // creates a default executor
        server.start();
        System.out.println("Server started on port " + PORT);
        System.out.println("Go to http://localhost:" + PORT + " in your browser.");
    }

    // Handler for serving HTML/CSS/JS frontend
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }

            // prevent directory traversal attacks
            if (path.contains("..")) {
                exchange.sendResponseHeaders(403, -1);
                return;
            }

            Path filePath = Paths.get("public" + path);
            if (!Files.exists(filePath) || Files.isDirectory(filePath)) {
                String response = "404 File Not Found";
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                return;
            }

            // Determine content type
            String contentType = "text/plain";
            if (path.endsWith(".html")) contentType = "text/html";
            else if (path.endsWith(".css")) contentType = "text/css";
            else if (path.endsWith(".js")) contentType = "application/javascript";
            else if (path.endsWith(".png")) contentType = "image/png";
            else if (path.endsWith(".svg")) contentType = "image/svg+xml";

            exchange.getResponseHeaders().set("Content-Type", contentType);
            
            byte[] fileBytes = Files.readAllBytes(filePath);
            exchange.sendResponseHeaders(200, fileBytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(fileBytes);
            os.close();
        }
    }

    // Handler for the REST API
    static class StudentApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Content-Type", "application/json");

            // Simple CORS support
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
                exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type,Authorization");
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String method = exchange.getRequestMethod();

            if ("GET".equals(method)) {
                handleGet(exchange);
            } else if ("POST".equals(method)) {
                handlePost(exchange);
            } else {
                exchange.sendResponseHeaders(405, -1); // Method Not Allowed
            }
        }

        private void handleGet(HttpExchange exchange) throws IOException {
            List<Student> students = db.getAllStudents();
            String jsonArray = "[\n" + students.stream()
                .map(Student::toJson)
                .collect(Collectors.joining(",\n")) + "\n]";
            
            byte[] responseBytes = jsonArray.getBytes();
            exchange.sendResponseHeaders(200, responseBytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(responseBytes);
            os.close();
        }

        private void handlePost(HttpExchange exchange) throws IOException {
            InputStream is = exchange.getRequestBody();
            String body = new BufferedReader(new InputStreamReader(is))
                    .lines().collect(Collectors.joining("\n"));
            
            // Simple manual JSON parsing (assuming clean input for this demo)
            String name = extractFieldValue(body, "name");
            String email = extractFieldValue(body, "email");
            String course = extractFieldValue(body, "course");
            String stream = extractFieldValue(body, "stream");
            String marksStr = extractFieldValue(body, "marks");
            String progressStr = extractFieldValue(body, "progress");

            if (name != null && email != null && course != null && stream != null && marksStr != null) {
                int marks = Integer.parseInt(marksStr);
                int progress = progressStr != null ? Integer.parseInt(progressStr) : 0;
                String result = marks >= 40 ? "Pass" : "Fail"; // auto calculate result if not provided
                
                Student newStudent = new Student(UUID.randomUUID().toString(), name, email, course, stream, marks, result, progress);
                db.addStudent(newStudent);

                String response = newStudent.toJson();
                byte[] responseBytes = response.getBytes();
                exchange.sendResponseHeaders(201, responseBytes.length); // 201 Created
                OutputStream os = exchange.getResponseBody();
                os.write(responseBytes);
                os.close();
            } else {
                String error = "{\"error\": \"Missing fields\"}";
                byte[] responseBytes = error.getBytes();
                exchange.sendResponseHeaders(400, responseBytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(responseBytes);
                os.close();
            }
        }
        
        // Very basic json field extractor
        private String extractFieldValue(String json, String field) {
            String pattern = "\"" + field + "\"\\s*:\\s*\"([^\"]+)\"";
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = p.matcher(json);
            if (m.find()) {
                return m.group(1);
            }
            return null;
        }
    }
}
