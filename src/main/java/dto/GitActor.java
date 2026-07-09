package dto;

/**
 * Representa los detalles básicos de identidad de un autor o committer de Git.
 *
 * @param name  El nombre del autor o committer.
 * @param email La dirección de correo electrónico registrada en el commit.
 * @param date  La fecha del commit.
 */
public record GitActor(
    String name,
    String email,
    String date
) {}
