package stringproblem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The cases every solution must pass. Each solution has its own test class that extends this
 * one and says which method to call, so both are checked against exactly the same cases.
 */
abstract class RemoveCharacterTestCases {

    /** Calls the solution under test. */
    abstract String remove(String input, char toRemove);

    // ---------- Positive cases: the character is there and every instance goes ----------

    static Stream<Arguments> removesEveryInstance() {
        return Stream.of(
                testCase("my secret message", 'm', "y secret essage"),
                testCase("banana", 'a', "bnn"),
                testCase("apple", 'a', "pple"),                   // first character
                testCase("hello", 'o', "hell"),                   // last character
                testCase("bookkeeper", 'e', "bookkpr"),           // consecutive repeats
                testCase("aaaa", 'a', ""),                        // only that character
                testCase("x", 'x', ""),                           // single character
                testCase("my secret message", ' ', "mysecretmessage"), // spaces
                testCase("a\tb\tc", '\t', "abc"),                 // tabs
                testCase("line1\nline2\n", '\n', "line1line2"),   // newlines
                testCase("a\r\nb\r\n", '\n', "a\rb\r"),           // Windows line ends: only \n goes
                testCase("a.b.c", '.', "abc"),                    // regex metacharacter
                testCase("price: $5 $10", '$', "price: 5 10"),
                testCase("C:\\temp\\new", '\\', "C:tempnew"),     // backslashes
                testCase("café", 'é', "caf"));                    // non-ASCII
    }

    @ParameterizedTest(name = "remove(\"{0}\", ''{1}'') = \"{2}\"")
    @MethodSource("removesEveryInstance")
    @DisplayName("removes every instance of the character")
    void removesEveryInstance(String input, char toRemove, String expected) {
        assertEquals(expected, remove(input, toRemove));
    }

    // ---------- Negative cases: nothing to remove, or invalid input ----------

    static Stream<Arguments> leavesStringUnchanged() {
        return Stream.of(
                testCase("hello", 'z'),        // character not present
                testCase("Hello", 'h'),        // case-sensitive: 'h' is not 'H'
                testCase("HELLO", 'l'),
                testCase("", 'a'),             // empty string
                testCase("   ", 'x'));         // whitespace only
    }

    @ParameterizedTest(name = "remove(\"{0}\", ''{1}'') is unchanged")
    @MethodSource("leavesStringUnchanged")
    @DisplayName("returns the same text when the character isn't there")
    void leavesStringUnchanged(String input, char toRemove) {
        assertEquals(input, remove(input, toRemove));
    }

    @Test
    @DisplayName("rejects a null string")
    void rejectsNull() {
        NullPointerException e = assertThrows(NullPointerException.class, () -> remove(null, 'a'));
        assertEquals(RemoveCharacter.NULL_INPUT_MESSAGE, e.getMessage());
    }

    // ---------- Known limit: an emoji is two chars, so it can't be removed with one ----------

    @Test
    @DisplayName("removing half of an emoji leaves the other half behind")
    void emojiHalfStaysBehind() {
        String grinningFace = "\uD83D\uDE00";   // 😀, stored as a surrogate pair
        String result = remove("a" + grinningFace + "b", '\uD83D');
        assertEquals("a\uDE00b", result);           // the low surrogate is left on its own
    }

    // ---------- Helpers: readable test names ----------

    /**
     * One case for {@link #removesEveryInstance}. Any argument holding a backslash, tab or line
     * break is wrapped in a {@link Named}, so the test name shows {@code \\}, {@code \t},
     * {@code \n} and {@code \r} instead of the raw characters; the test method still receives
     * the real values.
     */
    private static Arguments testCase(String input, char toRemove, String expected) {
        return Arguments.of(printable(input), printable(toRemove), printable(expected));
    }

    /** One case for {@link #leavesStringUnchanged}, named the same way. */
    private static Arguments testCase(String input, char toRemove) {
        return Arguments.of(printable(input), printable(toRemove));
    }

    /**
     * Returns {@code value} itself, or a {@link Named} with its escaped form when it holds a
     * backslash, tab or line break. Other values stay plain because {@link Named} rejects blank
     * names such as {@code ""} or {@code "   "}.
     */
    private static Object printable(String value) {
        String escaped = escape(value);
        return escaped.equals(value) ? value : Named.of(escaped, value);
    }

    private static Object printable(char value) {
        String escaped = escape(String.valueOf(value));
        return escaped.equals(String.valueOf(value)) ? value : Named.of(escaped, value);
    }

    /** Escapes the backslash first, so a literal {@code \t} in the text can't look like a tab. */
    private static String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("\t", "\\t")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
