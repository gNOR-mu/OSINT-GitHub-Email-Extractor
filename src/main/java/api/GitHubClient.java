package api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Logger;

public class GitHubClient {
    private static final Logger logger = Logger.getLogger(GitHubClient.class.getName());

    private final String TOKEN = System.getenv("GITHUB_TOKEN");
    private final HttpClient httpClient;

    public GitHubClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(60))
                .build();
        if (TOKEN != null && !TOKEN.isBlank()) {
            logger.info("Token 'GITHUB_TOKEN' detectado");
        } else {
            logger.info("Token 'GITHUB_TOKEN' no detectado");
        }
    }

    /**
     * Realiza una petición GET genérica a la API de GitHub incluyendo autenticación si está disponible.
     */
    private String sendGetRequest(String url) {
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/vnd.github.v3+json")
                .header("User-Agent", "osint-ghemail-app")
                .GET();

        if (TOKEN != null && !TOKEN.isBlank()) {
            requestBuilder.header("Authorization", "Bearer " + TOKEN);
        }

        HttpRequest request = requestBuilder.build();

        try {
            logger.info("Realizando petición GET a " + url);
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("Error en la llamada a la API: Código " + response.statusCode());
            }

            return response.body();

        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Fallo en la comunicación con GitHub", e);
        }
    }

    /**
     * Realiza un fetch de los commits mediante el endpoint de búsqueda (q=author).
     */
    public String fetchAuthorRepos(String username) {
        String url = String.format("https://api.github.com/search/commits?q=author:%s", username);
        return sendGetRequest(url);
    }

    /**
     * Realiza un fetch de todos los repositorios pertenecientes al usuario.
     */
    public String fetchUserRepos(String username) {
        String url = String.format("https://api.github.com/users/%s/repos?type=owner&sort=updated", username);
        return sendGetRequest(url);
    }

    /**
     * Realiza un fetch de los commits para una URL de repositorio específica.
     */
    public String fetchCommits(String commitsUrl) {
        return sendGetRequest(commitsUrl);
    }
}
