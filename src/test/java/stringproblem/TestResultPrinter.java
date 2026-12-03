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
 * the {@value #ENABLED_PROPERTY} system property is {@code true}, which the pom sets, and Maven's
 * surefire is running the tests. IntelliJ shows these names itself, and by default it passes the
 * pom's properties to its own test runs too, so the property alone isn't enough.
 */
public class TestResultPrinter implements TestExecutionListener {

    static final String ENABLED_PROPERTY = "stringproblem.printTestResults";

    private final boolean enabled = Boolean.getBoolean(ENABLED_PROPERTY) && runBySurefire();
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
        if (!enabled) {
            return;
        }
        if (isTestClass(identifier)) {
            report.add("");
            report.add(identifier.getDisplayName());
            report.add("  ⏭ every test skipped: " + reason);
        } else {
            lines.add("  ⏭ " + name(identifier) + " (skipped: " + reason + ")");
        }
    }

    /**
     * Records a finished test. A container, such as a parameterized test method or a test class,
     * is recorded only when it failed or was aborted on its own: then the tests in it may never
     * have run, so without this line the failure wouldn't show in the list at all. That happens
     * when a {@code @MethodSource} throws, or a {@code @BeforeAll} method fails.
     */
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
            String problem = problem(result, "class setup or cleanup (@BeforeAll, @AfterAll)");
            if (problem != null) {
                report.add(problem);
            }
        } else if (identifier.isTest()) {
            String problem = problem(result, name(identifier));
            lines.add(problem != null ? problem : "  ✅ " + name(identifier));
        } else {
            String problem = problem(result, name(identifier));
            if (problem != null) {
                lines.add(problem);
            }
        }
    }

    /** A ❌ or ⏭ line for a failed or aborted result, or {@code null} when it succeeded. */
    private static String problem(TestExecutionResult result, String what) {
        return switch (result.getStatus()) {
            case SUCCESSFUL -> null;
            case ABORTED -> "  ⏭ " + what + " (aborted)";
            case FAILED -> "  ❌ " + what + failure(result);
        };
    }

    /** Surefire sets this property in the JVM that runs the tests; IntelliJ doesn't. */
    public static boolean runBySurefire() {
        return System.getProperty("surefire.test.class.path") != null;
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

    /**
     * The first line of the failure's message after a dash, or the exception's class name when
     * it has no message, such as a plain {@code NullPointerException}.
     */
    private static String failure(TestExecutionResult result) {
        return result.getThrowable()
                .map(thrown -> {
                    String message = thrown.getMessage();
                    return message == null || message.isBlank()
                            ? thrown.getClass().getSimpleName()
                            : message.lines().findFirst().orElse("");
                })
                .map(text -> " — " + text)
                .orElse("");
    }
}
