package dto;

import java.util.List;

/**
 * Representa la respuesta envuelta del endpoint de búsqueda de commits de GitHub.
 *
 * @param totalCount        El número total de commits coincidentes encontrados.
 * @param incompleteResults Indica si la búsqueda arrojó resultados incompletos debido a un timeout en GitHub.
 * @param items             Lista de commits que coinciden con los criterios de búsqueda.
 */
public record CommitSearchResult(
    int totalCount,
    boolean incompleteResults,
    List<CommitResponse> items
) {}
