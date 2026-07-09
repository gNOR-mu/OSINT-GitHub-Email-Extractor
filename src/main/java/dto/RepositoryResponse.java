package dto;

/**
 * Representa la respuesta resumida de un repositorio de GitHub obtenida de la API.
 *
 * @param name       El nombre del repositorio.
 * @param fullName   El nombre completo del repositorio (propietario/nombre).
 * @param commitsUrl Plantilla de URL para consultar los commits del repositorio.
 */
public record RepositoryResponse(
    String name,
    String fullName,
    String commitsUrl
) {}
