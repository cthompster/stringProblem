package stringproblem.benchmark;

import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import stringproblem.RemoveCharacter;

/**
 * Compares the average time of every solution on English-like text. Run it with
 * {@code ./mvnw -q test-compile exec:exec}; it takes about three minutes.
 *
 * <p>{@code remove} is either {@code e}, which is about one character in ten, or {@code z},
 * which never appears, so nothing is removed. The numbers depend on the machine and JDK: compare
 * the solutions with each other, not with results from another computer.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
@State(Scope.Benchmark)
public class RemoveCharacterBenchmark {

    private static final String SAMPLE = "my secret message is hidden in plain sight. ";

    /** Length of the text, in {@code char}s. */
    @Param({"1000", "100000"})
    public int length;

    /** The character to remove. */
    @Param({"e", "z"})
    public String remove;

    private String text;
    private char toRemove;

    @Setup
    public void setUp() {
        text = SAMPLE.repeat(length / SAMPLE.length() + 1).substring(0, length);
        toRemove = remove.charAt(0);
    }

    @Benchmark
    public String byIteration() {
        return RemoveCharacter.removeByIteration(text, toRemove);
    }

    @Benchmark
    public String withReplace() {
        return RemoveCharacter.removeWithReplace(text, toRemove);
    }

    @Benchmark
    public String withStream() {
        return RemoveCharacter.removeWithStream(text, toRemove);
    }

    @Benchmark
    public String codePointByIteration() {
        return RemoveCharacter.removeCodePointByIteration(text, toRemove);
    }

    @Benchmark
    public String codePointWithReplace() {
        return RemoveCharacter.removeCodePointWithReplace(text, toRemove);
    }
}
