package stringproblem.history;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;

import stringproblem.TestResultPrinter;

/**
 * Adds a row to {@code test-history/test-runs.csv} after every {@code ./mvnw test}: when it ran,
 * the commit, how many tests passed, failed and were skipped, and how long they took. The page
 * {@code test-history/index.html} charts the rows.
 *
 * <p>JUnit loads this listener through {@code META-INF/services}. It saves only when Maven's
 * surefire runs the tests and {@link History#directory()} names a folder. IntelliJ passes the
 * pom's properties to its own test runs by default, and a run of one test from there would
 * otherwise be saved as a run of all of them. Saving can't fail the build: a problem is only
 * printed.
 */
public class TestHistoryRecorder implements TestExecutionListener {

    static final String NAME = "test-runs";
    static final String HEADER =
            "time,commit,uncommitted_changes,scope,tests,passed,failed,skipped,seconds";

    private final Optional<Path> directory = TestResultPrinter.runBySurefire()
            ? History.directory() : Optional.empty();
    private TestPlan testPlan;
    private long startNanos;
    private int passed;
    private int failed;
    private int skipped;

    @Override
    public void testPlanExecutionStarted(TestPlan testPlan) {
        this.testPlan = testPlan;
        startNanos = System.nanoTime();
        passed = 0;
        failed = 0;
        skipped = 0;
    }

    /**
     * A skipped class or method stands for all the tests in it. A parameterized method's cases
     * aren't known until it runs, so a skipped one counts as one test, and so does a skipped class
     * that holds only parameterized tests. Surefire's own count has the same limit.
     */
    @Override
    public void executionSkipped(TestIdentifier identifier, String reason) {
        long inside = testPlan == null ? 0
                : testPlan.getDescendants(identifier).stream().filter(TestIdentifier::isTest).count();
        skipped += (int) Math.max(1, inside);
    }

    /**
     * Counts each test. A class or method that fails on its own (a failing {@code @BeforeAll}, or
     * a {@code @MethodSource} that throws) counts as one failure, as surefire counts it.
     */
    @Override
    public void executionFinished(TestIdentifier identifier, TestExecutionResult result) {
        switch (result.getStatus()) {
            case SUCCESSFUL -> {
                if (identifier.isTest()) {
                    passed++;
                }
            }
            case FAILED -> failed++;
            case ABORTED -> skipped++;
        }
    }

    @Override
    public void testPlanExecutionFinished(TestPlan testPlan) {
        int tests = passed + failed + skipped;
        if (directory.isEmpty() || tests == 0) {
            return;
        }
        double seconds = (System.nanoTime() - startNanos) / 1e9;
        // surefire passes -Dtest=... on to the tests, so a run of only some tests can be marked
        String scope = System.getProperty("test", "").isBlank() ? "all" : "some";
        String row = String.join(",", History.now(), History.commitColumns(directory.get()), scope,
                String.valueOf(tests), String.valueOf(passed), String.valueOf(failed),
                String.valueOf(skipped), String.format(Locale.ROOT, "%.3f", seconds));
        try {
            Path page = History.save(directory.get(), NAME, HEADER, List.of(row));
            System.out.println();
            System.out.println("📈 Saved to the test history: " + page.toUri());
        } catch (IOException e) {
            System.out.println("Couldn't save the test history: " + e);
        }
    }
}
