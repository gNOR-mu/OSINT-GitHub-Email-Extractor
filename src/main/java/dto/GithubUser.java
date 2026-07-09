package dto;

/**
 * Representa la información detallada de perfil de un usuario de GitHub.
 *
 * @param login            El nombre de usuario o alias en GitHub.
 * @param id               El identificador numérico único del usuario en GitHub.
 * @param nodeId           Identificador único de nodo del usuario para la API GraphQL.
 * @param avatarUrl        La URL de la imagen de avatar del usuario.
 * @param gravatarId       El identificador de Gravatar del usuario (si está configurado).
 * @param url              URL base de la API del perfil de este usuario.
 * @param htmlUrl          URL de la página pública del perfil del usuario en el navegador.
 * @param followersUrl     URL de la API para obtener los seguidores de este usuario.
 * @param followingUrl     URL de la API para ver a quién sigue este usuario.
 * @param gistsUrl         URL de la API para listar los gists del usuario.
 * @param starredUrl       URL de la API para listar los repositorios marcados con estrella por el usuario.
 * @param subscriptionsUrl URL de la API para listar los repositorios a los que está suscrito el usuario.
 * @param organizationsUrl URL de la API para ver las organizaciones del usuario.
 * @param reposUrl         URL de la API para obtener el listado de repositorios públicos de este usuario.
 * @param eventsUrl        URL de la API para ver los eventos del usuario.
 * @param receivedEventsUrl URL de la API para listar los eventos recibidos por el usuario.
 * @param type             Tipo de cuenta (ej. "User" u "Organization").
 * @param userViewType     Tipo de vista de usuario definido por la plataforma de GitHub.
 * @param siteAdmin        Indica si el usuario es administrador del sitio de GitHub.
 */
public record GithubUser(
    String login,
    long id,
    String nodeId,
    String avatarUrl,
    String gravatarId,
    String url,
    String htmlUrl,
    String followersUrl,
    String followingUrl,
    String gistsUrl,
    String starredUrl,
    String subscriptionsUrl,
    String organizationsUrl,
    String reposUrl,
    String eventsUrl,
    String receivedEventsUrl,
    String type,
    String userViewType,
    boolean siteAdmin
) {}
