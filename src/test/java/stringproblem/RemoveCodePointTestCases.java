package stringproblem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The cases every code point solution must pass: like {@link RemoveCharacterTestCases}, but the
 * character to remove is a whole Unicode character ({@code int} code point), so an emoji can be
 * removed. Each solution has its own test class that extends this one.
 */
abstract class RemoveCodePointTestCases {

    private static final int GRINNING = 0x1F600;        // 😀
    private static final int GRINNING_EYES = 0x1F601;   // 😁: same first half as 😀
    private static final int G_CLEF = 0x1D11E;          // 𝄞, the musical symbol

    private static final String GRIN = Character.toString(GRINNING);
    private static final String EYES = Character.toString(GRINNING_EYES);
    private static final String CLEF = Character.toString(G_CLEF);
    /** The first half of 😀 (and of 😁) on its own. */
    private static final String FIRST_HALF = String.valueOf(GRIN.charAt(0));

    /** Calls the solution under test. */
    abstract String remove(String input, int codePoint);

    // ---------- Positive cases: every instance of the whole character goes ----------

    static Stream<Arguments> removesEveryInstance() {
        return Stream.of(
                testCase("I " + GRIN + " Java " + GRIN, GRINNING, "I  Java "),
                testCase(GRIN + GRIN + GRIN, GRINNING, ""),      // only that character
                testCase(GRIN + EYES, GRINNING, EYES),             // 😁 shares the first half
                testCase(CLEF + " music " + CLEF, G_CLEF, " music "),
                testCase("a" + GRIN + "a", 'a', GRIN),             // plain character, emoji stays
                testCase("my secret message", 'm', "y secret essage"),
                testCase("café", 'é', "caf"),                      // non-ASCII
                testCase(FIRST_HALF + GRIN, GRINNING, FIRST_HALF)); // a lone half before 😀 stays
    }

    @ParameterizedTest(name = "remove(\"{0}\", {1}) = \"{2}\"")
    @MethodSource("removesEveryInstance")
    @DisplayName("removes every instance of the whole character")
    void removesEveryInstance(String input, int codePoint, String expected) {
        assertEquals(expected, remove(input, codePoint));
    }

    // ---------- Negative cases: nothing to remove, or invalid input ----------

    static Stream<Arguments> leavesStringUnchanged() {
        return Stream.of(
                testCase(EYES, GRINNING),            // a different emoji
                testCase("hello", GRINNING),         // character not present
                testCase("Hello", 'h'),              // case-sensitive
                testCase("", GRINNING),              // empty string
                testCase(FIRST_HALF, GRINNING));     // half of 😀 on its own isn't 😀
    }

    @ParameterizedTest(name = "remove(\"{0}\", {1}) is unchanged")
    @MethodSource("leavesStringUnchanged")
    @DisplayName("returns the same text when the character isn't there")
    void leavesStringUnchanged(String input, int codePoint) {
        assertEquals(input, remove(input, codePoint));
    }

    static Stream<Arguments> notWholeCharacters() {
        return Stream.of(
                Arguments.of(TestNames.codePoint(0xD83D), "U+D83D"),       // first half of 😀
                Arguments.of(TestNames.codePoint(0xDE00), "U+DE00"),       // second half of 😀
                Arguments.of(TestNames.codePoint(-1), "-1"),               // below the range
                Arguments.of(TestNames.codePoint(0x110000), "0x110000"));  // above the range
    }

    @ParameterizedTest(name = "rejects {0}")
    @MethodSource("notWholeCharacters")
    @DisplayName("rejects a value that isn't a whole Unicode character")
    void rejectsNotWholeCharacter(int codePoint, String shownInMessage) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> remove("a" + GRIN + "b", codePoint));
        assertEquals(RemoveCharacter.BAD_CODE_POINT_MESSAGE + shownInMessage, e.getMessage());
    }

    @Test
    @DisplayName("rejects a null string")
    void rejectsNull() {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> remove(null, GRINNING));
        assertEquals(RemoveCharacter.NULL_INPUT_MESSAGE, e.getMessage());
    }

    // ---------- Helpers: readable test names ----------

    /** One case for {@link #removesEveryInstance}, with names from {@link TestNames}. */
    private static Arguments testCase(String input, int codePoint, String expected) {
        return Arguments.of(TestNames.printable(input), TestNames.codePoint(codePoint),
                TestNames.printable(expected));
    }

    /** One case for {@link #leavesStringUnchanged}, named the same way. */
    private static Arguments testCase(String input, int codePoint) {
        return Arguments.of(TestNames.printable(input), TestNames.codePoint(codePoint));
    }
}
