import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public class URLShortenerServer {

  private static final ConcurrentHashMap<String, String> urlMap = new ConcurrentHashMap<>();

  private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

  private static final int CODE_LENGTH = 6;

  private static String generateShortCode() {

    Random random = new Random();
    StringBuilder code = new StringBuilder();

    for (int i = 0; i < CODE_LENGTH; i++) {

      code.append(
          CHARACTERS.charAt(
              random.nextInt(
                  CHARACTERS.length())));
    }

    return code.toString();
  }

  public static void main(String[] args) throws Exception {

    int port = Integer.parseInt(
        System.getenv()
            .getOrDefault("PORT", "9090"));

    HttpServer server = HttpServer.create(
        new InetSocketAddress(port),
        0);

    server.createContext(
        "/",
        URLShortenerServer::handleRequest);

    server.setExecutor(null);

    server.start();

    System.out.println(
        "==================================");
    System.out.println(
        "URL Shortener Running");
    System.out.println(
        "Port : " + port);
    System.out.println(
        "Health : http://localhost:" + port + "/health");
    System.out.println(
        "==================================");
  }

  private static void handleRequest(
      HttpExchange exchange) throws IOException {

    exchange.getResponseHeaders()
        .add(
            "Access-Control-Allow-Origin",
            "*");

    String path = exchange.getRequestURI()
        .getPath();

    String query = exchange.getRequestURI()
        .getQuery();

    // HOME
    if (path.equals("/")) {

      String response = "<h2>Java URL Shortener API Running 🚀</h2>";

      exchange.sendResponseHeaders(
          200,
          response.getBytes().length);

      exchange.getResponseBody()
          .write(response.getBytes());

      exchange.close();
      return;
    }

    // HEALTH CHECK
    if (path.equals("/health")) {

      sendJson(
          exchange,
          200,
          "{\"status\":\"UP\"}");

      return;
    }

    // SHORTEN API
    if (path.equals("/shorten")) {

      if (query == null ||
          !query.startsWith("url=")) {

        sendJson(
            exchange,
            400,
            "{\"success\":false,\"message\":\"URL parameter missing\"}");

        return;
      }

      String longURL = URLDecoder.decode(
          query.substring(4),
          StandardCharsets.UTF_8);

      if (!longURL.startsWith("http://")
          &&
          !longURL.startsWith("https://")) {

        longURL = "https://" + longURL;
      }

      String shortCode;

      do {

        shortCode = generateShortCode();

      } while (urlMap.containsKey(
          shortCode));

      urlMap.put(
          shortCode,
          longURL);

      String host = exchange
          .getRequestHeaders()
          .getFirst("Host");

      String shortUrl = "http://"
          + host
          + "/"
          + shortCode;

      String response = "{"
          + "\"success\":true,"
          + "\"shortCode\":\""
          + shortCode
          + "\","
          + "\"shortUrl\":\""
          + shortUrl
          + "\""
          + "}";

      sendJson(
          exchange,
          200,
          response);

      return;
    }

    // REDIRECT
    String shortCode = path.substring(1);

    if (urlMap.containsKey(
        shortCode)) {

      String originalURL = urlMap.get(
          shortCode);

      exchange.getResponseHeaders()
          .add(
              "Location",
              originalURL);

      exchange.sendResponseHeaders(
          302,
          -1);

      exchange.close();

    } else {

      sendJson(
          exchange,
          404,
          "{\"success\":false,\"message\":\"Short URL Not Found\"}");
    }
  }

  private static void sendJson(
      HttpExchange exchange,
      int status,
      String response) throws IOException {

    exchange.getResponseHeaders()
        .set(
            "Content-Type",
            "application/json");

    exchange.sendResponseHeaders(
        status,
        response.getBytes().length);

    exchange.getResponseBody()
        .write(
            response.getBytes());

    exchange.close();
  }
}