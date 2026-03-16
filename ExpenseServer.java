import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class ExpenseServer {

static List<String> expenses = new ArrayList<>();

public static void main(String[] args) throws Exception {

    HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

    server.createContext("/api/expenses", ExpenseServer::handleRequest);

    server.setExecutor(null);
    server.start();

    System.out.println("Server running on http://localhost:8080");
}

private static void handleRequest(HttpExchange exchange) throws IOException {

    String method = exchange.getRequestMethod();

    // CORS headers (VERY IMPORTANT)
    exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
    exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET,POST,DELETE,OPTIONS");
    exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

    if (method.equalsIgnoreCase("OPTIONS")) {
        exchange.sendResponseHeaders(200, -1);
        return;
    }

    String response = "";

    if (method.equalsIgnoreCase("GET")) {

        response = expenses.toString();

    } else if (method.equalsIgnoreCase("POST")) {

        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        expenses.add(body);

        response = "Expense Added";

    } else if (method.equalsIgnoreCase("DELETE")) {

        expenses.clear();
        response = "All Expenses Deleted";

    } else {

        response = "Method Not Allowed";
    }

    byte[] respBytes = response.getBytes(StandardCharsets.UTF_8);
    exchange.sendResponseHeaders(200, respBytes.length);
    OutputStream os = exchange.getResponseBody();
    os.write(respBytes);
    os.close();
}


}
