package dto;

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
