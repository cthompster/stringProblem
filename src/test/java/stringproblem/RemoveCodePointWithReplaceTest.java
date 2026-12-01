package stringproblem;

import org.junit.jupiter.api.DisplayName;

/** Tests {@link RemoveCharacter#removeCodePointWithReplace(String, int)}. */
@DisplayName("Code point: removeCodePointWithReplace")
class RemoveCodePointWithReplaceTest extends RemoveCodePointTestCases {

    @Override
    String remove(String input, int codePoint) {
        return RemoveCharacter.removeCodePointWithReplace(input, codePoint);
    }
}
