package stringproblem.benchmark;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.openjdk.jmh.results.Result;
import org.openjdk.jmh.results.RunResult;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.CommandLineOptionException;
import org.openjdk.jmh.runner.options.CommandLineOptions;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import stringproblem.history.History;

/**
 * Runs {@link RemoveCharacterBenchmark}, then adds its results to
 * {@code test-history/benchmark-runs.csv}, one row per method and setting, for the page
 * {@code test-history/index.html} to chart. {@code ./mvnw -q test-compile exec:exec} runs it.
 *
 * <p>Any arguments are passed on to JMH, such as {@code -f 0} to run without forking. Results are
 * saved only when {@link History#directory()} names a folder.
 */
public final class BenchmarkHistory {

    static final String NAME = "benchmark-runs";
    static final String HEADER =
            "time,commit,uncommitted_changes,jdk,method,length,remove,microseconds,error";

    private BenchmarkHistory() {
    }

    public static void main(String[] args)
            throws RunnerException, CommandLineOptionException, IOException {
        Options options = new OptionsBuilder()
                .parent(new CommandLineOptions(args))
                .include(RemoveCharacterBenchmark.class.getName())
                .build();
        Collection<RunResult> results = new Runner(options).run();

        Optional<Path> directory = History.directory();
        if (directory.isEmpty() || results.isEmpty()) {
            return;
        }
        String start = String.join(",", History.now(), History.commitColumns(directory.get()),
                System.getProperty("java.version"));
        List<String> rows = new ArrayList<>();
        for (RunResult run : results) {
            Result<?> score = run.getPrimaryResult();
            if (!"us/op".equals(score.getScoreUnit())) {
                throw new IllegalStateException("expected microseconds, got " + score.getScoreUnit());
            }
            rows.add(String.join(",", start,
                    methodName(run.getParams().getBenchmark()),
                    run.getParams().getParam("length"),
                    run.getParams().getParam("remove"),
                    number(score.getScore()),
                    number(score.getScoreError())));
        }
        Path page = History.save(directory.get(), NAME, HEADER, rows);
        System.out.println();
        System.out.println("📈 Saved to the benchmark history: " + page.toUri());
    }

    /** {@code stringproblem.benchmark.RemoveCharacterBenchmark.byIteration} → {@code removeByIteration}. */
    static String methodName(String benchmark) {
        String method = benchmark.substring(benchmark.lastIndexOf('.') + 1);
        return "remove" + Character.toUpperCase(method.charAt(0)) + method.substring(1);
    }

    /** Up to four decimals; empty when JMH couldn't compute it (one measurement gives no error). */
    private static String number(double value) {
        return Double.isFinite(value) ? String.format(Locale.ROOT, "%.4f", value) : "";
    }
}
