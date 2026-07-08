package dto;

public record Verification(
    boolean verified,
    String reason,
    String signature,
    String payload,
    String verifiedAt
) {}
