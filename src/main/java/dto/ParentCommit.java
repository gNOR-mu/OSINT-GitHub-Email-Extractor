package dto;

public record ParentCommit(
    String sha,
    String url,
    String htmlUrl
) {}
