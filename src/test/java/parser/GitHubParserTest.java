package parser;

import dto.CommitResponse;
import dto.RepositoryResponse;
import dto.BranchResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GitHubParserTest {

  private GitHubParser parser;

  @BeforeEach
  public void setUp() {
    parser = new GitHubParser();
  }

  @Test
  public void testParseCommits_success() {
    String json = """
        {
          "total_count": 1,
          "incomplete_results": false,
          "items": [
            {
              "sha": "123456",
              "node_id": "node123",
              "commit": {
                "author": {
                  "name": "John Doe",
                  "email": "john.doe@gmail.com",
                  "date": "2026-07-09T18:00:00Z"
                },
                "committer": {
                  "name": "Jane Smith",
                  "email": "jane@smith.com",
                  "date": "2026-07-09T18:30:00Z"
                },
                "message": "Initial commit",
                "tree": {
                  "sha": "tree123",
                  "url": "https://api.github.com/tree123"
                },
                "url": "https://api.github.com/commit123",
                "comment_count": 0,
                "verification": {
                  "verified": true,
                  "reason": "valid",
                  "signature": "sig",
                  "payload": "payload",
                  "verified_at": "2026-07-09"
                }
              },
              "url": "https://api.github.com/commit123",
              "html_url": "https://github.com/commit123",
              "comments_url": "https://api.github.com/commit123/comments"
            }
          ]
        }
        """;

    List<CommitResponse> commits = parser.parseCommits(json);
    assertNotNull(commits);
    assertEquals(1, commits.size());

    CommitResponse commit = commits.get(0);
    assertEquals("123456", commit.sha());
    assertEquals("node123", commit.nodeId());
    assertNotNull(commit.commit());
    assertEquals("John Doe", commit.commit().author().name());
    assertEquals("john.doe@gmail.com", commit.commit().author().email());
    assertTrue(commit.commit().verification().verified());
  }

  @Test
  public void testParseCommits_error() {
    String invalidJson = "{ invalid_json }";
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      parser.parseCommits(invalidJson);
    });
    assertTrue(exception.getMessage().contains("Error al parsear el JSON de commits"));
  }

  @Test
  public void testParseCommitsList_success() {
    String json = """
        [
          {
            "sha": "abcdef",
            "commit": {
              "author": {
                "name": "Bob",
                "email": "bob@test.test",
                "date": "2026-07-09"
              },
              "message": "Fix bug"
            }
          }
        ]
        """;

    List<CommitResponse> commits = parser.parseCommitsList(json);
    assertNotNull(commits);
    assertEquals(1, commits.size());
    assertEquals("abcdef", commits.get(0).sha());
    assertEquals("Bob", commits.get(0).commit().author().name());
  }

  @Test
  public void testParseCommitsList_error() {
    String invalidJson = "[invalid]";
    assertThrows(RuntimeException.class, () -> {
      parser.parseCommitsList(invalidJson);
    });
  }

  @Test
  public void testParseRepositories_success() {
    String json = """
        [
          {
            "name": "test-repo",
            "full_name": "user/test-repo",
            "commits_url": "https://api.github.com/repos/user/test-repo/commits{/sha}"
          }
        ]
        """;

    List<RepositoryResponse> repos = parser.parseRepositories(json);
    assertNotNull(repos);
    assertEquals(1, repos.size());
    assertEquals("test-repo", repos.get(0).name());
    assertEquals("user/test-repo", repos.get(0).fullName());
    assertEquals("https://api.github.com/repos/user/test-repo/commits{/sha}", repos.get(0).commitsUrl());
  }

  @Test
  public void testParseRepositories_error() {
    String invalidJson = "[invalid]";
    assertThrows(RuntimeException.class, () -> {
      parser.parseRepositories(invalidJson);
    });
  }

  @Test
  public void testToJsonString_success() {
    RepositoryResponse repo = new RepositoryResponse("test", "user/test", "url");
    String jsonStr = parser.toJsonString(repo);
    assertNotNull(jsonStr);
    assertTrue(jsonStr.contains("\"name\" : \"test\""));
    assertTrue(jsonStr.contains("\"full_name\" : \"user/test\""));
  }

  @Test
  public void testParseBranches_success() {
    String json = """
        [
          {
            "name": "main"
          },
          {
            "name": "dev"
          }
        ]
        """;

    List<BranchResponse> branches = parser.parseBranches(json);
    assertNotNull(branches);
    assertEquals(2, branches.size());
    assertEquals("main", branches.get(0).name());
    assertEquals("dev", branches.get(1).name());
  }

  @Test
  public void testParseBranches_error() {
    String invalidJson = "[invalid]";
    assertThrows(RuntimeException.class, () -> {
      parser.parseBranches(invalidJson);
    });
  }
}
