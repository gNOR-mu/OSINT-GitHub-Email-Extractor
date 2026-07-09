package analyzer;

import dto.CommitInfo;
import dto.CommitResponse;
import dto.EmailLeak;
import dto.GitActor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class GitHubAnalyzerTest {

    private GitHubAnalyzer analyzer;
    private final Set<String> excludedEmails = Set.of("noreply@github.com", "safe@gmail.com");
    private final List<String> excludedDomains = List.of("@users.noreply.github.com");

    @BeforeEach
    public void setUp() {
        analyzer = new GitHubAnalyzer(excludedEmails, excludedDomains);
    }

    @Test
    public void testIsLeakedEmail_nullOrBlank() {
        assertFalse(analyzer.isLeakedEmail(null));
        assertFalse(analyzer.isLeakedEmail(""));
        assertFalse(analyzer.isLeakedEmail("   "));
    }

    @Test
    public void testIsLeakedEmail_excludedEmail() {
        assertFalse(analyzer.isLeakedEmail("noreply@github.com"));
        assertFalse(analyzer.isLeakedEmail("NOREPLY@github.com"));
        assertFalse(analyzer.isLeakedEmail("safe@gmail.com"));
    }

    @Test
    public void testIsLeakedEmail_excludedDomain() {
        assertFalse(analyzer.isLeakedEmail("user@users.noreply.github.com"));
        assertFalse(analyzer.isLeakedEmail("someone@USERS.NOREPLY.GITHUB.COM"));
    }

    @Test
    public void testIsLeakedEmail_leakedEmail() {
        assertTrue(analyzer.isLeakedEmail("leak@gmail.com"));
        assertTrue(analyzer.isLeakedEmail("john.doe@company.com"));
    }

    @Test
    public void testObtainLeaks_nullOrEmpty() {
        assertTrue(analyzer.obtainLeaks(null).isEmpty());
        assertTrue(analyzer.obtainLeaks(new ArrayList<>()).isEmpty());
    }

    @Test
    public void testObtainLeaks_noCommitInfo() {
        CommitResponse commitResponse = new CommitResponse(
                "123",
                "node",
                null,
                "url",
                "html",
                "commUrl",
                null,
                null,
                null);
        List<EmailLeak> leaks = analyzer.obtainLeaks(List.of(commitResponse));
        assertTrue(leaks.isEmpty());
    }

    @Test
    public void testObtainLeaks_withAuthorLeakOnly() {
        GitActor author = new GitActor("Author", "leak@gmail.com", "2026-07-09");
        CommitInfo info = new CommitInfo(author, null, "message", null, "url", 0, null);
        CommitResponse commitResponse = new CommitResponse(
                "123", "node", info, "url", "htmlUrl", "commUrl", null, null, null);

        List<EmailLeak> leaks = analyzer.obtainLeaks(List.of(commitResponse));
        assertEquals(1, leaks.size());
        assertEquals("Author", leaks.get(0).author());
        assertEquals("leak@gmail.com", leaks.get(0).email());
        assertEquals("htmlUrl", leaks.get(0).url());
    }

    @Test
    public void testObtainLeaks_withCommitterLeakOnly() {
        GitActor committer = new GitActor("Committer", "leak@gmail.com", "2026-07-09");
        CommitInfo info = new CommitInfo(null, committer, "message", null, "url", 0, null);
        CommitResponse commitResponse = new CommitResponse(
                "123", "node", info, "url", "htmlUrl", "commUrl", null, null, null);

        List<EmailLeak> leaks = analyzer.obtainLeaks(List.of(commitResponse));
        assertEquals(1, leaks.size());
        assertEquals("Committer", leaks.get(0).author());
        assertEquals("leak@gmail.com", leaks.get(0).email());
    }

    @Test
    public void testObtainLeaks_bothSameEmail() {
        GitActor author = new GitActor("Author", "leak@gmail.com", "2026-07-09");
        GitActor committer = new GitActor("Committer", "leak@gmail.com", "2026-07-09");
        CommitInfo info = new CommitInfo(author, committer, "message", null, "url", 0, null);
        CommitResponse commitResponse = new CommitResponse(
                "123", "node", info, "url", "htmlUrl", "commUrl", null, null, null);

        // Debería registrar solo el del autor porque son el mismo correo
        List<EmailLeak> leaks = analyzer.obtainLeaks(List.of(commitResponse));
        assertEquals(1, leaks.size());
        assertEquals("Author", leaks.get(0).author());
        assertEquals("leak@gmail.com", leaks.get(0).email());
    }

    @Test
    public void testObtainLeaks_bothDifferentEmail() {
        GitActor author = new GitActor("Author", "author-leak@gmail.com", "2026-07-09");
        GitActor committer = new GitActor("Committer", "committer-leak@gmail.com", "2026-07-09");
        CommitInfo info = new CommitInfo(author, committer, "message", null, "url", 0, null);
        CommitResponse commitResponse = new CommitResponse(
                "123", "node", info, "url", "htmlUrl", "commUrl", null, null, null);

        // Debería registrar ambos
        List<EmailLeak> leaks = analyzer.obtainLeaks(List.of(commitResponse));
        assertEquals(2, leaks.size());
        assertEquals("author-leak@gmail.com", leaks.get(0).email());
        assertEquals("committer-leak@gmail.com", leaks.get(1).email());
    }

    @Test
    public void testGetUniqueEmails() {
        List<EmailLeak> leaks = List.of(
                new EmailLeak("Auth1", "email1@gmail.com", "tag", "date", "url"),
                new EmailLeak("Auth2", "email1@gmail.com", "tag", "date", "url"),
                new EmailLeak("Auth3", "email2@gmail.com", "tag", "date", "url"));

        Set<String> uniqueEmails = analyzer.getUniqueEmails(leaks);
        assertEquals(2, uniqueEmails.size());
        assertTrue(uniqueEmails.contains("email1@gmail.com"));
        assertTrue(uniqueEmails.contains("email2@gmail.com"));
    }
}
