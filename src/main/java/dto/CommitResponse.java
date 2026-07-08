package dto;

import java.util.List;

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
