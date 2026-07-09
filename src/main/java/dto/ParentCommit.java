package dto;

/**
 * Representa la referencia a un commit padre de un commit en el historial de Git.
 *
 * @param sha     Identificador hash SHA del commit padre.
 * @param url     URL de la API para obtener detalles del commit padre.
 * @param htmlUrl URL de la interfaz web para visualizar el commit padre.
 */
public record ParentCommit(
    String sha,
    String url,
    String htmlUrl
) {}
