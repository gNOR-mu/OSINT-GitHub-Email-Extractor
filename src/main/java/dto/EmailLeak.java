package dto;

/**
 * Representa la información consolidada de una filtración de correo electrónico detectada.
 *
 * @param author Nombre del autor o committer que expuso la dirección de correo.
 * @param email  Dirección de correo electrónico personal expuesta.
 * @param tag    Etiqueta identificativa de advertencia.
 * @param date   Fecha del commit en formato de texto.
 * @param url    URL para visualizar el commit afectado en GitHub.
 */
public record EmailLeak(
        String author,
        String email,
        String tag,
        String date,
        String url) {

    @Override
    public String toString() {
        return String.format("¡Filtración detectada! URL del Commit: %s%n - %s <%s>%s (Fecha: %s)",
                url,
                author,
                email != null ? email : "N/A",
                tag,
                date);
    }
}
