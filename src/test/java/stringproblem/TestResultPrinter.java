package stringproblem;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.support.descriptor.ClassSource;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;

/**
 * After all tests have run, prints every test by its display name with a result mark, grouped
 * by test class:
 *
 * <pre>
 * Solution 1: removeByIteration
 *   ✅ removes every instance of the character › remove("banana", 'a') = "bnn"
 * </pre>
 *
 * <p>Surefire's own listing can only show method names with [1], [2] ... for parameterized
 * tests. JUnit loads this listener through {@code META-INF/services}, but it prints only when
 * the {@value #ENABLED_PROPERTY} system property is {@code true}, which the pom sets for
 * {@code ./mvnw test}. IntelliJ shows these names itself, so it doesn't print there.
 */
public class TestResultPrinter implements TestExecutionListener {

    static final String ENABLED_PROPERTY = "stringproblem.printTestResults";

    private final boolean enabled = Boolean.getBoolean(ENABLED_PROPERTY);
    /** Results of the test class running now. */
    private final List<String> lines = new ArrayList<>();
    /** Finished test classes: their names and results, printed when all tests have run. */
    private final List<String> report = new ArrayList<>();
    private TestPlan testPlan;

    @Override
    public void testPlanExecutionStarted(TestPlan testPlan) {
        this.testPlan = testPlan;
    }

    /**
     * Prints the results once every test has run. Printing earlier would make surefire store
     * the lines in the XML report as output of whichever test starts next.
     */
    @Override
    public void testPlanExecutionFinished(TestPlan testPlan) {
        report.addAll(lines);
        lines.clear();
        if (!report.isEmpty()) {
            report.forEach(System.out::println);
            report.clear();
        }
    }

    @Override
    public void executionSkipped(TestIdentifier identifier, String reason) {
        if (enabled && identifier.isTest()) {
            lines.add("  ⏭ " + name(identifier) + " (skipped: " + reason + ")");
        }
    }

    @Override
    public void executionFinished(TestIdentifier identifier, TestExecutionResult result) {
        if (!enabled) {
            return;
        }
        if (isTestClass(identifier)) {
            report.add("");
            report.add(identifier.getDisplayName());
            report.addAll(lines);
            lines.clear();
            return;
        }
        if (!identifier.isTest()) {
            return;
        }
        switch (result.getStatus()) {
            case SUCCESSFUL -> lines.add("  ✅ " + name(identifier));
            case ABORTED -> lines.add("  ⏭ " + name(identifier) + " (aborted)");
            case FAILED -> lines.add("  ❌ " + name(identifier) + failure(result));
        }
    }

    private static boolean isTestClass(TestIdentifier identifier) {
        return identifier.getSource().filter(ClassSource.class::isInstance).isPresent();
    }

    /**
     * A parameterized case is named after its test method too, such as
     * {@code removes every instance of the character › remove("x", 'x') = ""}.
     */
    private String name(TestIdentifier identifier) {
        Optional<TestIdentifier> parent = testPlan == null ? Optional.empty()
                : testPlan.getParent(identifier);
        boolean inMethodContainer = parent
                .map(p -> p.isContainer() && !isTestClass(p))
                .orElse(false);
        return inMethodContainer
                ? parent.get().getDisplayName() + " › " + identifier.getDisplayName()
                : identifier.getDisplayName();
    }

    /** The first line of the failure's message, after a dash. */
    private static String failure(TestExecutionResult result) {
        return result.getThrowable()
                .map(Throwable::getMessage)
                .map(message -> " — " + message.lines().findFirst().orElse(""))
                .orElse("");
    }
}
