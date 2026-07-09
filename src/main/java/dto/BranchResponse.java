package dto;

/**
 * Representa una rama de un repositorio de GitHub devuelta por la API.
 *
 * @param name El nombre de la rama (por ejemplo, "main", "master", "dev").
 */
public record BranchResponse(
    String name
) {}
