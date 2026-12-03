# stringProblem

Define a Java class to solve this problem:<br>
Given a String and a Character, remove all instances of the Character in the String

Solve this two ways:<br>
1. Iterate through the String, one character at a time<br>
2. Find a method in the String class that can solve this in one line<br>

Write methods for each solution.

Afterwards, write a TestNG or JUnit class for each solution which tests these methods.<br>
Include both positive and negative cases for validations.

## Solution

A Java 17 Maven project tested with JUnit 5.

| Method | How it works |
|---|---|
| `removeByIteration(String, char)` | Solution 1: a loop over the `char`s, keeping the others in a `StringBuilder` |
| `removeWithReplace(String, char)` | Solution 2: `String.replace(CharSequence, CharSequence)` in one line |
| `removeWithStream(String, char)` | Solution 3: `chars().filter(...)` collected into a new string |
| `removeCodePointByIteration(String, int)` | Like solution 1, but one whole Unicode character (code point) at a time, so it can remove an emoji |
| `removeCodePointWithReplace(String, int)` | Like solution 2, for a whole Unicode character |

| File | What it holds |
|---|---|
| `src/main/java/stringproblem/RemoveCharacter.java` | All five methods and a small `main` demo |
| `src/test/java/stringproblem/RemoveCharacterTestCases.java` | The shared cases for the three `char` solutions, as parameterized tests |
| `src/test/java/stringproblem/RemoveByIterationTest.java`, `RemoveWithReplaceTest.java`, `RemoveWithStreamTest.java` | Run every `char` case against solutions 1, 2 and 3 |
| `src/test/java/stringproblem/RemoveCodePointTestCases.java` | The shared cases for the two code point methods |
| `src/test/java/stringproblem/RemoveCodePointByIterationTest.java`, `RemoveCodePointWithReplaceTest.java` | Run every code point case against each code point method |
| `src/test/java/stringproblem/TestNames.java` | Readable test names for tabs, line breaks, backslashes, surrogate halves and code points |
| `src/test/java/stringproblem/TestResultPrinter.java` | Lists every test by name with its result after `./mvnw test` (registered in `src/test/resources/META-INF/services`) |
| `src/test/java/stringproblem/benchmark/RemoveCharacterBenchmark.java` | JMH benchmark comparing all five methods |
| `src/test/java/stringproblem/benchmark/BenchmarkHistory.java` | Runs the benchmark and saves its results to the history |
| `src/test/java/stringproblem/history/`, `src/test/resources/stringproblem/history/index.html` | Save every test run's totals to `test-history/` and chart the test and benchmark history on a web page |
| `.github/workflows/test.yml`, `.github/scripts/test_summary.py` | Run the tests on GitHub and show the results on each run's summary page |
| `.github/dependabot.yml` | Opens pull requests for new versions of JUnit, JMH, the Maven plugins and the GitHub actions |
| `mvnw`, `mvnw.cmd`, `.mvn/wrapper/` | Maven Wrapper: downloads and runs Maven 3.10.0, checked against its SHA-256 |

All methods are case-sensitive, never change the input string, and throw `NullPointerException` for a
`null` string. When there is nothing to remove, the `replace` versions may return the same `String` object
they were given.

The three `char` solutions can't remove an emoji or another character that Java stores as two `char`s
(a surrogate pair); a test checks that removing one half leaves the other half behind. The code point
methods take the whole character as an `int`, such as `0x1F600` for 😀, and remove it completely. They
reject a surrogate half or a value outside the Unicode range with `IllegalArgumentException`.

**`char` solutions, positive cases:** every instance is removed, including the first or last character,
consecutive repeats, a string made only of that character, spaces, tabs and newlines (removing `\n` from
`\r\n` line ends leaves the `\r`), regex characters such as `.` and `$`, backslashes, and non-ASCII
characters.<br>
**`char` solutions, negative cases:** the character isn't present, a different case (`'h'` vs `"Hello"`),
an empty or whitespace-only string (all returned unchanged), and a `null` string (rejected).

**Code point methods, positive cases:** emoji and other characters outside the Basic Multilingual Plane
are removed whole; removing 😀 keeps 😁, which shares its first half; plain and non-ASCII characters
are removed as before; emoji next to a removed character stay whole.<br>
**Code point methods, negative cases:** a different emoji, a character that isn't present, a different case,
an empty string, and half of 😀 on its own (all returned unchanged); surrogate halves and values outside
the Unicode range (rejected); and a `null` string (rejected).

### Running the tests

Requires JDK 17+. Maven isn't needed: the Maven Wrapper downloads the right version on first use.
From the project folder:

```
./mvnw test
```

On Windows, use `mvnw.cmd test`. If you have Maven installed, `mvn test` works too.

Expected: every test passes (`Failures: 0, Errors: 0`).

### Seeing the results

- **Terminal:** after the tests, `./mvnw test` lists every test by name, grouped by test class, with
  ✅, ❌ (with the first line of the failure message) or ⏭ for skipped, just before Maven's summary:

  ```
  Solution 1: removeByIteration
    ✅ removes every instance of the character › remove("banana", 'a') = "bnn"
  ```

- **IntelliJ:** run the tests from the IDE for a clickable tree with the same names; a failure shows the
  expected and actual values side by side.
- **Report files:** `target/surefire-reports/TEST-*.xml` holds every test with its display name, time and
  any failure, in JUnit's standard XML format.
- **GitHub:** the tests run for every pull request and every push to `master`
  (`.github/workflows/test.yml`). Each run's summary page (in the **Actions** tab, or **Details** next to
  a pull request's check) shows a table per test class and every test by name, made from the XML reports
  by `.github/scripts/test_summary.py`.
- **History page:** every run on your computer is saved, so you can see the results over time (below).

### The history page

Every `./mvnw test` adds one row to `test-history/test-runs.csv`: when it ran, the commit (and whether
there were uncommitted changes), how many tests passed, failed and were skipped, and how long they took.
The benchmark adds its results to `test-history/benchmark-runs.csv`. After each run Maven prints the
page's address:

```
📈 Saved to the test history: file:///.../stringProblem/test-history/index.html
```

Open `test-history/index.html` in a browser (reload it after a run). It shows:

- **Tests:** the latest result, tests per run (passed, failed, skipped; ❌ and the count above any run with
  a failure), how long each run took, and every run as a table.
- **Benchmark:** each method's time per run for the text length and character you choose, so you can see
  whether a change made a method faster or slower; the numbers are in a table too.

Hover over a chart, or select it and use the arrow keys, to read each run. A run of only some tests
(`-Dtest=...`) is saved too and marked with `*`.

The folder is ignored by git and kept by `./mvnw clean`, so the history is your own; delete the folder to
start again. Runs from IntelliJ and on GitHub aren't saved (GitHub shows its own results, above).

### Running the demo

`main` in `RemoveCharacter` prints the three `char` solutions for one message and the two code
point methods for a message with an emoji. Run it from IntelliJ, or:

```
./mvnw -q compile
java -cp target/classes stringproblem.RemoveCharacter
```

### Running the benchmark

`RemoveCharacterBenchmark` uses [JMH](https://github.com/openjdk/jmh), OpenJDK's benchmark harness, to time
all five methods on English-like text of 1,000 and 100,000 characters. It removes either `e` (about one
character in ten) or `z` (which never appears). It isn't part of `./mvnw test`; run it on its own, which
takes about three minutes:

```
./mvnw -q test-compile exec:exec
```

Each run's results are added to the [history page](#the-history-page).

One run on an Apple M5 Pro Mac with JDK 17 (average microseconds per call; lower is faster):

| Method | 1,000 chars, remove `e` | 1,000 chars, remove `z` | 100,000 chars, remove `e` | 100,000 chars, remove `z` |
|---|---|---|---|---|
| `removeByIteration` | 0.88 | 0.91 | 87 | 94 |
| `removeWithReplace` | 0.81 | 0.04 | 83 | 3.2 |
| `removeWithStream` | 2.7 | 2.7 | 237 | 233 |
| `removeCodePointByIteration` | 0.82 | 0.99 | 104 ± 70 | 115 ± 129 |
| `removeCodePointWithReplace` | 0.79 | 0.04 | 86 | 3.1 |

- **When there is something to remove**, the loop and `replace` take about the same time; the stream is
  about three times slower, from the stream's own overhead: a filter call and a collector call for
  every character.
- **When there is nothing to remove**, the `replace` versions are 25 to 30 times faster: `String.replace`
  finds no match and returns the original string without copying it.
- The code point versions cost about the same as their `char` versions. The two results marked ± varied a
  lot between measurements in this run; the others were steady.

Timings depend on the machine and JDK, so compare the methods with each other rather than with these
numbers.
