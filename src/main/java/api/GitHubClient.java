package api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Logger;

/**
 * Cliente HTTP para interactuar con la API Rest de GitHub.
 * <p>
 * Permite realizar peticiones GET autenticadas (si se provee la variable de entorno {@code GITHUB_TOKEN})
 * o anónimas para recuperar repositorios y listados de commits de un usuario.
 * </p>
 */
public class GitHubClient {
    private static final Logger logger = Logger.getLogger(GitHubClient.class.getName());

    private final String TOKEN = System.getenv("GITHUB_TOKEN");
    private final HttpClient httpClient;

    /**
     * Inicializa una nueva instancia de {@code GitHubClient}.
     * Configura el cliente HTTP interno con un tiempo de espera de conexión de 60 segundos
     * y comprueba la disponibilidad del token de acceso de GitHub en las variables de entorno.
     */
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
     * Realiza un fetch de todos los repositorios públicos en los que participa el usuario (como propietario o colaborador).
     */
    public String fetchUserRepos(String username) {
        String url = String.format("https://api.github.com/users/%s/repos?type=all&sort=updated", username);
        return sendGetRequest(url);
    }

    /**
     * Realiza un fetch de los commits para un repositorio y una rama de desarrollo específicos.
     *
     * @param repoFullName El nombre completo del repositorio (propietario/nombre).
     * @param branchName   El nombre de la rama.
     * @return El JSON crudo de la respuesta con el listado de commits.
     */
    public String fetchCommits(String repoFullName, String branchName) {
        String url = String.format("https://api.github.com/repos/%s/commits?sha=%s", repoFullName, branchName);
        return sendGetRequest(url);
    }

    /**
     * Realiza un fetch de las ramas para un repositorio de GitHub específico.
     *
     * @param repoFullName El nombre completo del repositorio (propietario/nombre).
     * @return El JSON crudo de la respuesta con el listado de ramas.
     */
    public String fetchBranches(String repoFullName) {
        String url = String.format("https://api.github.com/repos/%s/branches", repoFullName);
        return sendGetRequest(url);
    }
}
