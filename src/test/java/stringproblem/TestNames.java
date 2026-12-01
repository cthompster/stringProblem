package stringproblem;

import org.junit.jupiter.api.Named;

/**
 * Readable names for parameterized test arguments. An argument that would print badly in a test
 * name is wrapped in a {@link Named}: JUnit shows the name, and the test method still receives
 * the real value.
 */
final class TestNames {

    private TestNames() {
    }

    /**
     * Returns {@code value} itself, or a {@link Named} with its escaped form when it holds a
     * backslash, tab, line break or lone surrogate half. Other values stay plain because
     * {@link Named} rejects blank names such as {@code ""} or {@code "   "}.
     */
    static Object printable(String value) {
        String escaped = escape(value);
        return escaped.equals(value) ? value : Named.of(escaped, value);
    }

    /** The same for a single {@code char}. */
    static Object printable(char value) {
        String escaped = escape(String.valueOf(value));
        return escaped.equals(String.valueOf(value)) ? value : Named.of(escaped, value);
    }

    /**
     * Names a code point argument {@code U+1F600 😀}. A surrogate half is named without the
     * character, which can't be shown on its own, and a value outside the Unicode range is
     * named by its number, in hex when it's positive.
     */
    static Named<Integer> codePoint(int value) {
        if (!Character.isValidCodePoint(value)) {
            String number = value < 0 ? String.valueOf(value) : String.format("0x%X", value);
            return Named.of(number, value);
        }
        String hex = String.format("U+%04X", value);
        boolean surrogateHalf = value >= Character.MIN_SURROGATE
                && value <= Character.MAX_SURROGATE;
        String shown = surrogateHalf ? "(surrogate half)" : Character.toString(value);
        return Named.of(hex + " " + shown, value);
    }

    /**
     * Shows a backslash, tab and line breaks as {@code \\}, {@code \t}, {@code \n} and
     * {@code \r}, and a lone surrogate half as a Java Unicode escape. The backslash is escaped
     * too, so a literal backslash followed by {@code t} can't look like a tab.
     */
    static String escape(String value) {
        StringBuilder result = new StringBuilder(value.length());
        value.codePoints().forEach(c -> {
            switch (c) {
                case '\\' -> result.append("\\\\");
                case '\t' -> result.append("\\t");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                default -> {
                    if (c >= Character.MIN_SURROGATE && c <= Character.MAX_SURROGATE) {
                        result.append(String.format("\\u%04X", c));
                    } else {
                        result.appendCodePoint(c);
                    }
                }
            }
        });
        return result.toString();
    }
}
