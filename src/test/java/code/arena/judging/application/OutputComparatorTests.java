package code.arena.judging.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OutputComparatorTests {
    private final OutputComparator comparator = new OutputComparator();

    @Test
    void ignoresWhitespaceButRequiresExactTokenContentsAndOrder() {
        assertTrue(comparator.matches("  12\t34\n", "12  34"));
        assertFalse(comparator.matches("12 34", "34 12"));
        assertFalse(comparator.matches("12", "012"));
    }

    @Test
    void treatsWhitespaceOnlyOutputsAsEquivalentEmptyTokenSequences() {
        assertTrue(comparator.matches(" \t\n", ""));
        assertFalse(comparator.matches("", "0"));
    }
}
