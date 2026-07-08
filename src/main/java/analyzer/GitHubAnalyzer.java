package analyzer;

import dto.CommitResponse;
import dto.EmailLeak;
import dto.GitActor;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class GitHubAnalyzer {

    private static final Logger logger = Logger.getLogger(GitHubAnalyzer.class.getName());

    private final Set<String> excludedEmails;
    private final List<String> excludedDomains;

    public GitHubAnalyzer(Set<String> excludedEmails, List<String> excludedDomains) {
        this.excludedEmails = excludedEmails;
        this.excludedDomains = excludedDomains;
    }

    /**
     * Valida si un email es una filtración real (no es de tipo noreply).
     */
    public boolean isLeakedEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        String cleanEmail = email.trim().toLowerCase();

        if (excludedEmails.contains(cleanEmail)) {
            return false;
        }

        for (String domain : excludedDomains) {
            if (cleanEmail.endsWith(domain)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Obtiene y retorna una lista de DTOs EmailLeak con la información de los
     * correos filtrados.
     */
    public List<EmailLeak> obtainLeaks(List<CommitResponse> commits) {
        List<EmailLeak> leaks = new ArrayList<>();
        if (commits == null) {
            return leaks;
        }
        for (CommitResponse c : commits) {
            if (c.commit() == null) {
                continue;
            }

            String commitUrl = c.htmlUrl() != null ? c.htmlUrl() : c.url();

            GitActor author = c.commit().author();
            if (author != null) {
                String email = author.email();
                if (isLeakedEmail(email)) {
                    leaks.add(new EmailLeak(author.name(), email, " [¡FILTRADO!]", author.date(), commitUrl));
                }
            }

            GitActor commiter = c.commit().committer();
            if (commiter != null) {
                String email = commiter.email();
                boolean differentFromAuthor = author == null || !email.equalsIgnoreCase(author.email());
                if (differentFromAuthor && isLeakedEmail(email)) {
                    leaks.add(new EmailLeak(commiter.name(), email, " [¡FILTRADO!]", commiter.date(), commitUrl));
                }
            }
        }
        return leaks;
    }

    /**
     * Analiza la lista de commits en busca de correos electrónicos personales
     * expuestos e imprime el reporte.
     */
    public void analyzeAndPrintLeaks(List<CommitResponse> commits) {
        logger.info("Iniciando análisis de posibles filtraciones de correos...");
        List<EmailLeak> leaks = obtainLeaks(commits);

        leaks.forEach(leak -> logger.warning(leak.toString()));

        if (!leaks.isEmpty()) {
            logger.severe("¡ATENCIÓN! Se detectaron " + leaks.size() + " filtraciones de correos reales.");
            logger.severe("Correos únicos filtrados detectados: " + getUniqueEmails(leaks));
        } else {
            logger.info("No se detectaron filtraciones de correos reales (todos los commits están protegidos).");
        }
    }

    /**
     * Obtiene los emails únicos filtrados detectados
     * 
     * @param commits
     * @return
     */
    public Set<String> getUniqueEmails(List<EmailLeak> leaks) {
        return leaks.stream()
                .map(EmailLeak::email)
                .collect(Collectors.toSet());
    }
}
