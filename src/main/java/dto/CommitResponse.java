package dto;

import java.util.List;

/**
 * Representa la respuesta de la API de GitHub al consultar un commit específico o listados de commits.
 * Contiene tanto la información de Git como la información del usuario de GitHub asociado.
 *
 * @param sha         Identificador hash SHA del commit.
 * @param nodeId      Identificador de nodo único para GraphQL.
 * @param commit      Detalles del commit de Git (autor, mensaje, etc.).
 * @param url         URL de la API de GitHub para este commit.
 * @param htmlUrl     URL de la interfaz web de GitHub para ver este commit.
 * @param commentsUrl URL de la API para obtener comentarios de este commit.
 * @param author      Usuario de GitHub asociado al autor del commit (si está enlazado).
 * @param committer   Usuario de GitHub asociado al committer (si está enlazado).
 * @param parents     Lista de commits padres.
 */
public record CommitResponse(
    String sha,
    String nodeId,
    CommitInfo commit,
    String url,
    String htmlUrl,
    String commentsUrl,
    GithubUser author,
    GithubUser committer,
    List<ParentCommit> parents
) {}
