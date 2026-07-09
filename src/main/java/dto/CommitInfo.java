package dto;

/**
 * Representa la información detallada del contenido de un commit de Git en GitHub.
 *
 * @param author       El autor original que escribió el código del commit.
 * @param committer    La persona o entidad que aplicó el commit al repositorio.
 * @param message      El mensaje explicativo del commit.
 * @param tree         Referencia al objeto árbol (GitTree) asociado a este commit.
 * @param url          La URL de la API de GitHub para consultar este commit.
 * @param commentCount Cantidad de comentarios realizados sobre este commit.
 * @param verification Información sobre el estado de la firma criptográfica (GPG/SSH) del commit.
 */
public record CommitInfo(
    GitActor author,
    GitActor committer,
    String message,
    GitTree tree,
    String url,
    int commentCount,
    Verification verification
) {}
