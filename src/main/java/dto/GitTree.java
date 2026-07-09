package dto;

/**
 * Representa la referencia al objeto árbol de Git que agrupa los archivos y directorios de un commit.
 *
 * @param sha Identificador hash SHA único del árbol.
 * @param url URL de la API de GitHub para consultar los detalles de este árbol.
 */
public record GitTree(
    String sha,
    String url
) {}
