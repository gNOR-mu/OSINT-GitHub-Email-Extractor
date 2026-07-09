import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.concurrent.Callable;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.logging.Handler;

import analyzer.GitHubAnalyzer;
import api.GitHubClient;
import dto.CommitResponse;
import dto.RepositoryResponse;
import dto.BranchResponse;
import parser.GitHubParser;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

/**
 * Clase principal y punto de entrada de la aplicación CLI {@code osint-ghemail-app}.
 * <p>
 * Esta clase utiliza Picocli para el procesamiento de argumentos de línea de comandos,
 * permitiendo escanear repositorios de GitHub en busca de direcciones de correo electrónico
 * expuestas en los commits de un usuario en particular.
 * </p>
 */
@Command(name = "osint-ghemail-app", mixinStandardHelpOptions = true, version = "1.0", description = "Extrae correos expuestos de commits de GitHub.")
public class Main implements Callable<Integer> {

    static {
        System.setProperty("java.util.logging.SimpleFormatter.format",
                "[%1$tF %1$tT] [%4$-7s] %5$s %6$s%n");
    }

    private static final Logger logger = Logger.getLogger(Main.class.getName());
    private static final Set<String> EXCLUDED_EMAILS = Set.of("noreply@github.com");
    private static final List<String> EXCLUDED_DOMAINS = List.of("@users.noreply.github.com");

    /**
     * Punto de entrada principal de la aplicación de consola.
     *
     * @param args Argumentos de la línea de comandos.
     */
    public static void main(String[] args) {
        int exitCode = new CommandLine(new Main()).execute(args);
        System.exit(exitCode);
    }

    /**
     * Nombre de usuario de GitHub cuyo historial de commits se va a auditar.
     */
    @Option(names = { "-u", "--username" }, required = true, description = "El usuario objetivo de GitHub")
    private String username;

    /**
     * Indicador para habilitar la salida detallada de logs técnicos de nivel FINE en la consola.
     */
    @Option(names = { "-v", "--verbose" }, description = "Muestra detalles técnicos en consola")
    private boolean verbose;

    /**
     * Indicador para realizar un escaneo profundo recorriendo recursivamente todos los
     * repositorios públicos propiedad del usuario objetivo, en lugar del escaneo rápido predeterminado.
     */
    @Option(names = { "-d",
            "--deep" }, description = "Realiza un análisis exhaustivo de todos los repositorios públicos del usuario")
    private boolean deepScan;

    /**
     * Ejecuta el flujo principal del escaneo.
     *
     * @return Código de estado de salida (0 si finaliza con éxito, 1 si ocurre algún error).
     */
    @Override
    public Integer call() {
        configureLogging();

        logger.info("Iniciando escaneo para: " + username);

        GitHubClient client = new GitHubClient();
        GitHubParser parser = new GitHubParser();
        GitHubAnalyzer analyzer = new GitHubAnalyzer(EXCLUDED_EMAILS, EXCLUDED_DOMAINS);

        try {
            List<CommitResponse> commits;
            if (deepScan) {
                commits = performDeepScan(client, parser);
            } else {
                // Obtener JSON crudo de la API de búsqueda (Fast scan)
                String rawJson = fetchCommitsJson(client);
                // Parsear JSON a DTOs
                commits = parseCommits(parser, rawJson);
            }

            // Analizar posibles filtraciones
            analyzer.analyzeAndPrintLeaks(commits);

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Ocurrió un error procesando la solicitud: " + e.getMessage(), e);
            return 1;
        }

        return 0;
    }

    /**
     * Configura dinámicamente el nivel de logs si se activa el modo detallado (verbose).
     */
    private void configureLogging() {
        if (verbose) {
            Logger rootLogger = Logger.getLogger("");
            for (Handler handler : rootLogger.getHandlers()) {
                handler.setLevel(Level.FINE);
            }
        }
    }

    /**
     * Realiza un escaneo profundo de todos los repositorios públicos del usuario.
     *
     * @param client El cliente de API de GitHub.
     * @param parser El parseador de respuestas JSON.
     * @return La lista de commits recopilados sin duplicados.
     */
    private List<CommitResponse> performDeepScan(GitHubClient client, GitHubParser parser) {
        logger.info("Realizando escaneo profundo (extrayendo repositorios públicos)...");
        String reposJson = client.fetchUserRepos(username);
        List<RepositoryResponse> repos = parser.parseRepositories(reposJson);
        logger.info("Se encontraron " + repos.size() + " repositorios públicos.");

        List<CommitResponse> commits = new ArrayList<>();
        Set<String> processedCommitShas = new HashSet<>();
        for (RepositoryResponse repo : repos) {
            scanRepository(client, parser, repo, processedCommitShas, commits);
        }
        return commits;
    }

    /**
     * Escanea las ramas y recupera commits de un repositorio individual.
     */
    private void scanRepository(GitHubClient client, GitHubParser parser, RepositoryResponse repo,
                                 Set<String> processedCommitShas, List<CommitResponse> commits) {
        try {
            String branchesJson = client.fetchBranches(repo.fullName());
            List<BranchResponse> branches = parser.parseBranches(branchesJson);
            logger.info("Se encontraron " + branches.size() + " ramas en el repositorio: " + repo.fullName());

            for (BranchResponse branch : branches) {
                scanBranch(client, parser, repo, branch, processedCommitShas, commits);
            }
        } catch (Exception e) {
            logger.warning("No se pudieron obtener las ramas para el repositorio " + repo.fullName() + ": " + e.getMessage());
        }
    }

    /**
     * Escanea los commits de una rama específica de un repositorio.
     */
    private void scanBranch(GitHubClient client, GitHubParser parser, RepositoryResponse repo, BranchResponse branch,
                            Set<String> processedCommitShas, List<CommitResponse> commits) {
        if (repo.commitsUrl() == null) {
            return;
        }
        try {
            String commitsJson = client.fetchCommits(repo.fullName(), branch.name());
            List<CommitResponse> repoCommits = parser.parseCommitsList(commitsJson);

            int addedCount = 0;
            for (CommitResponse c : repoCommits) {
                if (processedCommitShas.add(c.sha())) {
                    commits.add(c);
                    addedCount++;
                }
            }
            logger.fine("  Rama [" + branch.name() + "]: " + repoCommits.size() + " commits (" + addedCount + " nuevos)");
        } catch (Exception e) {
            logger.warning("  No se pudieron obtener commits para la rama " + branch.name() + " del repositorio " + repo.fullName() + ": " + e.getMessage());
        }
    }

    /**
     * Realiza la petición HTTP para obtener los commits del usuario.
     */
    private String fetchCommitsJson(GitHubClient client) throws Exception {
        String rawJson = client.fetchAuthorRepos(username);
        logger.fine("Respuesta cruda recibida con éxito.");
        return rawJson;
    }

    /**
     * Convierte el JSON crudo a objetos DTO.
     */
    private List<CommitResponse> parseCommits(GitHubParser parser, String rawJson) {
        List<CommitResponse> commits = parser.parseCommits(rawJson);
        logger.info("Se encontraron " + commits.size() + " commits.");
        return commits;
    }
}
