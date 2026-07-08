package dto;

public record CommitInfo(
    GitActor author,
    GitActor committer,
    String message,
    GitTree tree,
    String url,
    int commentCount,
    Verification verification
) {}
