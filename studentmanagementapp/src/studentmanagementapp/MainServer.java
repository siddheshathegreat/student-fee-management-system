package studentmanagementapp;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MainServer {

    static class Student {
        String name, roll, course;
        double totalFees, paidFees;

        Student(String name, String roll, String course, double totalFees, double paidFees) {
            this.name = name;
            this.roll = roll;
            this.course = course;
            this.totalFees = totalFees;
            this.paidFees = paidFees;
        }

        double getDue() {
            return totalFees - paidFees;
        }
    }

    static List<Student> students = new ArrayList<>();

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(new InetSocketAddress(5500), 0);
        server.createContext("/", new MyHandler());
        server.setExecutor(null);
        server.start();

        System.out.println("Fee Management System Running...");
        System.out.println("Open http://localhost:5500/");
    }

    static class MyHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {

                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

                String name = "", roll = "", course = "";
                double total = 0, paid = 0;

                String[] pairs = body.split("&");

                for (String pair : pairs) {
                    String[] keyValue = pair.split("=");
                    if (keyValue.length == 2) {
                        String key = URLDecoder.decode(keyValue[0], "UTF-8");
                        String value = URLDecoder.decode(keyValue[1], "UTF-8");

                        switch (key) {
                            case "name": name = value; break;
                            case "roll": roll = value; break;
                            case "course": course = value; break;
                            case "total": total = Double.parseDouble(value); break;
                            case "paid": paid = Double.parseDouble(value); break;
                        }
                    }
                }

                students.add(new Student(name, roll, course, total, paid));
            }

            String query = exchange.getRequestURI().getQuery();
            if (query != null && query.startsWith("delete=")) {
                try {
                    int index = Integer.parseInt(query.split("=")[1]);
                    if (index >= 0 && index < students.size()) {
                        students.remove(index);
                    }
                } catch (Exception ignored) {}
            }

            StringBuilder table = new StringBuilder();
            table.append("<table class='styled-table'>");
            table.append("<tr><th>Name</th><th>Roll</th><th>Course</th><th>Total</th><th>Paid</th><th>Due</th><th>Action</th></tr>");

            for (int i = 0; i < students.size(); i++) {
                Student s = students.get(i);
                table.append("<tr>")
                        .append("<td>").append(s.name).append("</td>")
                        .append("<td>").append(s.roll).append("</td>")
                        .append("<td>").append(s.course).append("</td>")
                        .append("<td>").append(s.totalFees).append("</td>")
                        .append("<td>").append(s.paidFees).append("</td>")
                        .append("<td>").append(s.getDue()).append("</td>")
                        .append("<td><a class='delete-btn' href='/?delete=").append(i).append("'>Delete</a></td>")
                        .append("</tr>");
            }

            table.append("</table>");

            String response =
                    "<html><head><title>Fee Management System</title>" +
                    "<style>" +
                    "body { margin:0; font-family: 'Segoe UI'; background: linear-gradient(135deg,#667eea,#764ba2); display:flex; justify-content:center; padding:40px; }" +
                    ".container { background:white; padding:30px; border-radius:15px; width:90%; max-width:1000px; box-shadow:0 10px 25px rgba(0,0,0,0.2); }" +
                    "h1 { text-align:center; margin-bottom:20px; }" +
                    "input { padding:10px; margin:8px 5px; border-radius:6px; border:1px solid #ccc; }" +
                    "button { padding:10px 20px; border:none; border-radius:6px; background:#667eea; color:white; cursor:pointer; }" +
                    "button:hover { background:#5a67d8; }" +
                    ".styled-table { width:100%; border-collapse:collapse; margin-top:20px; }" +
                    ".styled-table th, .styled-table td { padding:12px; text-align:center; }" +
                    ".styled-table th { background:#667eea; color:white; }" +
                    ".styled-table tr:nth-child(even) { background:#f3f3f3; }" +
                    ".styled-table tr:hover { background:#e2e8f0; }" +
                    ".delete-btn { color:white; background:#e53e3e; padding:6px 10px; border-radius:5px; text-decoration:none; }" +
                    ".delete-btn:hover { background:#c53030; }" +
                    "</style></head>" +
                    "<body><div class='container'>" +
                    "<h1>Fee Management System</h1>" +
                    "<form method='POST'>" +
                    "<input type='text' name='name' placeholder='Student Name' required>" +
                    "<input type='text' name='roll' placeholder='Roll No' required>" +
                    "<input type='text' name='course' placeholder='Course' required>" +
                    "<input type='number' name='total' placeholder='Total Fees' required>" +
                    "<input type='number' name='paid' placeholder='Paid Fees' required>" +
                    "<button type='submit'>Add</button>" +
                    "</form>" +
                    table.toString() +
                    "</div></body></html>";

            exchange.sendResponseHeaders(200, response.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }
}