package stringproblem;

import org.junit.jupiter.api.DisplayName;

/** Tests {@link RemoveCharacter#removeCodePointByIteration(String, int)}. */
@DisplayName("Code point: removeCodePointByIteration")
class RemoveCodePointByIterationTest extends RemoveCodePointTestCases {

    @Override
    String remove(String input, int codePoint) {
        return RemoveCharacter.removeCodePointByIteration(input, codePoint);
    }
}
