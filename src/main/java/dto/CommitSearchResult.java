package dto;

import java.util.List;

public record CommitSearchResult(
    int totalCount,
    boolean incompleteResults,
    List<CommitResponse> items
) {}
