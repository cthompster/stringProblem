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

| File | What it holds |
|---|---|
| `src/main/java/stringproblem/RemoveCharacter.java` | `removeByIteration` (solution 1: a loop with a `StringBuilder`), `removeWithReplace` (solution 2: `String.replace(CharSequence, CharSequence)` in one line) and a small `main` demo |
| `src/test/java/stringproblem/RemoveCharacterTestCases.java` | The shared positive and negative cases, as parameterized tests |
| `src/test/java/stringproblem/RemoveByIterationTest.java` | Runs every case against solution 1 |
| `src/test/java/stringproblem/RemoveWithReplaceTest.java` | Runs every case against solution 2 |
| `.github/workflows/test.yml` | Runs the tests on GitHub |
| `.github/dependabot.yml` | Opens pull requests for new versions of JUnit, the Maven plugins and the GitHub actions |
| `mvnw`, `mvnw.cmd`, `.mvn/wrapper/` | Maven Wrapper: downloads and runs Maven 3.10.0, checked against its SHA-256 |

Both methods are case-sensitive, never change the input string, and throw `NullPointerException` for a
`null` string. When there is nothing to remove, `removeWithReplace` may return the same `String` object it
was given. They work on single `char`s, so they can't remove an emoji or another character that Java
stores as two `char`s; a test checks that removing one half leaves the other half behind.

**Positive cases:** every instance is removed, including the first or last character, consecutive repeats,
a string made only of that character, spaces, tabs and newlines (removing `\n` from `\r\n` line ends
leaves the `\r`), regex characters such as `.` and `$`, backslashes, and non-ASCII characters.<br>
**Negative cases:** the character isn't present, a different case (`'h'` vs `"Hello"`), an empty or
whitespace-only string (all returned unchanged), and a `null` string (rejected).

### Running the tests

Requires JDK 17+. Maven isn't needed: the Maven Wrapper downloads the right version on first use.
From the project folder:

```
./mvnw test
```

On Windows, use `mvnw.cmd test`. If you have Maven installed, `mvn test` works too.

Expected: every test passes (`Failures: 0, Errors: 0`), the same number for each solution.

The tests also run on GitHub for every pull request and every push to `master`
(`.github/workflows/test.yml`).

### Running the demo

`main` in `RemoveCharacter` prints both solutions for one message. Run it from IntelliJ, or:

```
./mvnw -q compile
java -cp target/classes stringproblem.RemoveCharacter
```

