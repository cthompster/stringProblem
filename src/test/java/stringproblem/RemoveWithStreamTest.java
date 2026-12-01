package stringproblem;

import org.junit.jupiter.api.DisplayName;

/** Tests solution 3: {@link RemoveCharacter#removeWithStream(String, char)}. */
@DisplayName("Solution 3: removeWithStream")
class RemoveWithStreamTest extends RemoveCharacterTestCases {

    @Override
    String remove(String input, char toRemove) {
        return RemoveCharacter.removeWithStream(input, toRemove);
    }
}
