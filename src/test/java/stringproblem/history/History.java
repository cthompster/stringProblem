package stringproblem.history;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * The history folder: one CSV file per kind of run, which every run adds rows to, and a web page
 * ({@code index.html}) that charts them.
 *
 * <p>The page can't read the CSV files itself when it's opened straight from the disk (browsers
 * block that), so each CSV file also gets a small script holding the same text, which the page
 * loads. The CSV files are the record; the scripts and the page are rewritten from them every
 * time.
 *
 * <p>Nothing is saved unless the {@value #DIRECTORY_PROPERTY} system property names the folder,
 * as the pom does for {@code ./mvnw test} and the benchmark. Nothing is saved on a CI server
 * either (the {@code CI} environment variable is {@code true}), such as GitHub Actions.
 */
public final class History {

    public static final String DIRECTORY_PROPERTY = "stringproblem.historyDir";

    private static final String PAGE = "/stringproblem/history/index.html";

    private History() {
    }

    /** The history folder, or empty when nothing should be saved. */
    public static Optional<Path> directory() {
        String directory = System.getProperty(DIRECTORY_PROPERTY, "");
        if (directory.isBlank() || "true".equalsIgnoreCase(System.getenv("CI"))) {
            return Optional.empty();
        }
        return Optional.of(Path.of(directory));
    }

    /**
     * Adds rows to {@code <name>.csv}, starting the file with {@code header} if it's new, then
     * rewrites {@code <name>.js} and the page.
     *
     * @return the page to open
     */
    public static Path save(Path directory, String name, String header, List<String> rows)
            throws IOException {
        Files.createDirectories(directory);
        Path csv = directory.resolve(name + ".csv");
        if (Files.notExists(csv)) {
            Files.writeString(csv, header + "\n", StandardCharsets.UTF_8);
        }
        Files.write(csv, rows, StandardCharsets.UTF_8, StandardOpenOption.APPEND);

        String script = "window.HISTORY = window.HISTORY || {};\n"
                + "window.HISTORY[" + jsString(name) + "] = "
                + jsString(Files.readString(csv, StandardCharsets.UTF_8)) + ";\n";
        Files.writeString(directory.resolve(name + ".js"), script, StandardCharsets.UTF_8);

        Path page = directory.resolve("index.html");
        try (InputStream template = History.class.getResourceAsStream(PAGE)) {
            if (template == null) {
                throw new IOException("missing " + PAGE + " on the classpath");
            }
            Files.copy(template, page, StandardCopyOption.REPLACE_EXISTING);
        }
        return page;
    }

    /** The current time to the second, such as {@code 2026-12-02T14:03:52+01:00}. */
    public static String now() {
        return OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString();
    }

    /**
     * The commit the code was at, for the {@code commit} and {@code uncommitted_changes} columns:
     * such as {@code 8d970a0,no}, or {@code ,} when git can't tell (git missing, or not a
     * repository).
     *
     * <p>Git is asked about the folder that holds the history folder, which is the project for
     * {@code test-history/}. A history folder elsewhere would record that other folder's commit.
     */
    public static String commitColumns(Path directory) {
        Path project = directory.toAbsolutePath().getParent();
        String commit = git(project, "rev-parse", "--short", "HEAD");
        if (commit == null || commit.isEmpty()) {
            return ",";
        }
        String changes = git(project, "status", "--porcelain", "--untracked-files=no");
        return commit + "," + (changes == null ? "" : changes.isEmpty() ? "no" : "yes");
    }

    /** Runs git and returns its trimmed output, or {@code null} if it fails. */
    private static String git(Path folder, String... arguments) {
        String[] command = new String[arguments.length + 3];
        command[0] = "git";
        command[1] = "-C";
        command[2] = folder.toString();
        System.arraycopy(arguments, 0, command, 3, arguments.length);
        try {
            Process process = new ProcessBuilder(command)
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            String output = new String(process.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8);
            return process.waitFor() == 0 ? output.trim() : null;
        } catch (IOException e) {
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    /** A JavaScript string literal, also safe inside an HTML {@code <script>} element. */
    static String jsString(String text) {
        StringBuilder literal = new StringBuilder("\"");
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"' -> literal.append("\\\"");
                case '\\' -> literal.append("\\\\");
                case '\n' -> literal.append("\\n");
                case '\r' -> literal.append("\\r");
                case '<' -> literal.append("\\u003C");
                default -> {
                    if (c < 0x20 || c == ' ' || c == ' ') {
                        literal.append(String.format("\\u%04X", (int) c));
                    } else {
                        literal.append(c);
                    }
                }
            }
        }
        return literal.append('"').toString();
    }
}
