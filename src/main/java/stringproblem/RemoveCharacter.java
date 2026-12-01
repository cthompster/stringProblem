package stringproblem;

import java.util.Objects;

/**
 * Removes every instance of a character from a string, solved several ways.
 *
 * <p>Solutions 1 to 3 take a {@code char}: a loop, one line with {@link String#replace}, and a
 * stream. A {@code char} can't hold a character outside the Basic Multilingual Plane, such as an
 * emoji, which Java stores as two {@code char}s (a surrogate pair). Passing one half of such a
 * pair to these methods removes only that half and leaves the other behind.
 *
 * <p>The code point versions, {@link #removeCodePointByIteration} and
 * {@link #removeCodePointWithReplace}, take a whole Unicode character as an {@code int}, so they
 * can remove an emoji. They reject a surrogate half or a value outside the Unicode range with an
 * {@link IllegalArgumentException}.
 *
 * <p>All methods are case-sensitive and never change the input string (Java strings can't be
 * changed). When there is nothing to remove, the {@code replace} versions may return the same
 * {@code String} object they were given; the others always build a new one. A {@code null}
 * input is rejected with a {@link NullPointerException}.
 */
public final class RemoveCharacter {

    /** The message of the {@link NullPointerException} thrown for a {@code null} input. */
    static final String NULL_INPUT_MESSAGE = "input must not be null";

    /** The start of the message of the {@link IllegalArgumentException} for a bad code point. */
    static final String BAD_CODE_POINT_MESSAGE = "not a whole Unicode character: ";

    private RemoveCharacter() {
    }

    /**
     * Solution 1: walks through the string one character at a time and keeps every
     * character that isn't {@code toRemove}.
     *
     * @param input    the string to clean, not {@code null}
     * @param toRemove the character to remove
     * @return {@code input} without any {@code toRemove} characters
     * @throws NullPointerException if {@code input} is {@code null}
     */
    public static String removeByIteration(String input, char toRemove) {
        Objects.requireNonNull(input, NULL_INPUT_MESSAGE);
        StringBuilder result = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char current = input.charAt(i);
            if (current != toRemove) {
                result.append(current);
            }
        }
        return result.toString();
    }

    /**
     * Solution 2: one line with {@link String#replace(CharSequence, CharSequence)}, which
     * replaces every occurrence (not just the first) with an empty string.
     *
     * @param input    the string to clean, not {@code null}
     * @param toRemove the character to remove
     * @return {@code input} without any {@code toRemove} characters
     * @throws NullPointerException if {@code input} is {@code null}
     */
    public static String removeWithReplace(String input, char toRemove) {
        return Objects.requireNonNull(input, NULL_INPUT_MESSAGE)
                .replace(String.valueOf(toRemove), "");
    }

    /**
     * Solution 3: streams the string's {@code char}s, keeps every one that isn't
     * {@code toRemove}, and collects the rest into a new string.
     *
     * @param input    the string to clean, not {@code null}
     * @param toRemove the character to remove
     * @return {@code input} without any {@code toRemove} characters
     * @throws NullPointerException if {@code input} is {@code null}
     */
    public static String removeWithStream(String input, char toRemove) {
        Objects.requireNonNull(input, NULL_INPUT_MESSAGE);
        return input.chars()
                .filter(c -> c != toRemove)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();
    }

    /**
     * Like {@link #removeByIteration}, but walks through the string one whole Unicode character
     * (code point) at a time, so it can remove a character such as an emoji.
     *
     * @param input     the string to clean, not {@code null}
     * @param codePoint the Unicode character to remove, such as {@code 0x1F600} for 😀
     * @return {@code input} without any {@code codePoint} characters
     * @throws NullPointerException     if {@code input} is {@code null}
     * @throws IllegalArgumentException if {@code codePoint} is a surrogate half or outside the
     *                                  Unicode range
     */
    public static String removeCodePointByIteration(String input, int codePoint) {
        Objects.requireNonNull(input, NULL_INPUT_MESSAGE);
        checkWholeCharacter(codePoint);
        StringBuilder result = new StringBuilder(input.length());
        int i = 0;
        while (i < input.length()) {
            int current = input.codePointAt(i);
            if (current != codePoint) {
                result.appendCodePoint(current);
            }
            i += Character.charCount(current);
        }
        return result.toString();
    }

    /**
     * Like {@link #removeWithReplace}, but removes a whole Unicode character (code point), so it
     * can remove a character such as an emoji.
     *
     * @param input     the string to clean, not {@code null}
     * @param codePoint the Unicode character to remove, such as {@code 0x1F600} for 😀
     * @return {@code input} without any {@code codePoint} characters
     * @throws NullPointerException     if {@code input} is {@code null}
     * @throws IllegalArgumentException if {@code codePoint} is a surrogate half or outside the
     *                                  Unicode range
     */
    public static String removeCodePointWithReplace(String input, int codePoint) {
        Objects.requireNonNull(input, NULL_INPUT_MESSAGE);
        checkWholeCharacter(codePoint);
        return input.replace(Character.toString(codePoint), "");
    }

    /**
     * Rejects a value that isn't a whole Unicode character: one outside 0 to 0x10FFFF, or a
     * surrogate half (0xD800 to 0xDFFF), which is only half of a character on its own.
     */
    private static void checkWholeCharacter(int codePoint) {
        boolean surrogateHalf = codePoint >= Character.MIN_SURROGATE
                && codePoint <= Character.MAX_SURROGATE;
        if (!Character.isValidCodePoint(codePoint) || surrogateHalf) {
            throw new IllegalArgumentException(BAD_CODE_POINT_MESSAGE + describe(codePoint));
        }
    }

    /**
     * Writes a code point the way Unicode does, {@code U+D83D}; a value above the Unicode range
     * in hex, {@code 0x110000}; and a negative value as a plain number, {@code -1}.
     */
    private static String describe(int codePoint) {
        if (codePoint < 0) {
            return String.valueOf(codePoint);
        }
        return codePoint > Character.MAX_CODE_POINT
                ? String.format("0x%X", codePoint)
                : String.format("U+%04X", codePoint);
    }

    /** Small demo that prints every solution for two messages. */
    public static void main(String[] args) {
        String message = "my secret message";
        char toRemove = 'm';
        System.out.println("Original:       " + message);
        System.out.println("By iteration:   " + removeByIteration(message, toRemove));
        System.out.println("With replace(): " + removeWithReplace(message, toRemove));
        System.out.println("With stream:    " + removeWithStream(message, toRemove));

        int grinningFace = 0x1F600;
        String emojiMessage = "I " + Character.toString(grinningFace) + " Java";
        System.out.println();
        System.out.println("Original:                  " + emojiMessage);
        System.out.println("Code point, by iteration:  "
                + removeCodePointByIteration(emojiMessage, grinningFace));
        System.out.println("Code point, with replace:  "
                + removeCodePointWithReplace(emojiMessage, grinningFace));
    }
}
