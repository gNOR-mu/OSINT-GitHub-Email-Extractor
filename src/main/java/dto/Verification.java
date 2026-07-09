package dto;

/**
 * Representa el estado de verificación de firma de un commit de GitHub (GPG, SSH o S/MIME).
 *
 * @param verified   Indica si el commit posee una firma válida verificada por GitHub.
 * @param reason     El motivo de la verificación o fallo (ej. "valid", "bad_email").
 * @param signature  La firma GPG/SSH en formato de texto (bloque base64).
 * @param payload    El contenido original firmado.
 * @param verifiedAt Fecha de la verificación.
 */
public record Verification(
    boolean verified,
    String reason,
    String signature,
    String payload,
    String verifiedAt
) {}
