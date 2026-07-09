package parser;

import dto.CommitResponse;
import dto.CommitSearchResult;
import dto.RepositoryResponse;
import dto.BranchResponse;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

/**
 * Analizador/Parser para procesar las respuestas JSON de la API de GitHub.
 * <p>
 * Utiliza Jackson Databind para deserializar respuestas de búsqueda,
 * listados de commits y detalles de repositorios a objetos DTO correspondientes.
 * </p>
 */
public class GitHubParser {

    private final ObjectMapper objectMapper;

    /**
     * Inicializa una nueva instancia de {@code GitHubParser}.
     * Configura el {@link ObjectMapper} para manejar nombres de propiedades en formato snake_case
     * e ignorar propiedades JSON desconocidas o adicionales que no tengan correspondencia en los DTOs.
     */
    public GitHubParser() {
        this.objectMapper = JsonMapper.builder()
                .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .build();
    }

    /**
     * Convierte el JSON crudo de la búsqueda a una lista de DTOs.
     */
    public List<CommitResponse> parseCommits(String jsonContent) {
        try {
            CommitSearchResult result = objectMapper.readValue(jsonContent, CommitSearchResult.class);
            return result.items();
        } catch (JacksonException e) {
            throw new RuntimeException("Error al parsear el JSON de commits", e);
        }
    }

    /**
     * Convierte una lista cruda de commits (JSON Array) a una lista de DTOs CommitResponse.
     */
    public List<CommitResponse> parseCommitsList(String jsonContent) {
        try {
            return objectMapper.readValue(jsonContent, objectMapper.getTypeFactory().constructCollectionType(List.class, CommitResponse.class));
        } catch (JacksonException e) {
            throw new RuntimeException("Error al parsear el listado de commits", e);
        }
    }

    /**
     * Convierte el JSON crudo de repositorios a una lista de RepositoryResponse.
     */
    public List<RepositoryResponse> parseRepositories(String jsonContent) {
        try {
            return objectMapper.readValue(jsonContent, objectMapper.getTypeFactory().constructCollectionType(List.class, RepositoryResponse.class));
        } catch (JacksonException e) {
            throw new RuntimeException("Error al parsear el JSON de repositorios", e);
        }
    }

    /**
     * Convierte el JSON crudo de ramas a una lista de BranchResponse.
     *
     * @param jsonContent El contenido JSON con el listado de ramas.
     * @return Una lista de objetos {@link BranchResponse}.
     */
    public List<BranchResponse> parseBranches(String jsonContent) {
        try {
            return objectMapper.readValue(jsonContent, objectMapper.getTypeFactory().constructCollectionType(List.class, BranchResponse.class));
        } catch (JacksonException e) {
            throw new RuntimeException("Error al parsear el JSON de ramas", e);
        }
    }

    /**
     * Vuelca un objeto a formato JSON String con formato legible (pretty print).
     */
    public String toJsonString(Object data) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(data);
        } catch (JacksonException e) {
            throw new RuntimeException("Error al serializar a JSON", e);
        }
    }
}
