package io.vasuvo.minetoriogear;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ShortfallTest {

    private static final Map<String, Integer> NEEDS = Map.of("pickaxe", 1, "iron", 4);

    @Test
    void usesTheSubstituteWhenTheRestIsThere() {
        var result = Shortfall.of(NEEDS, Map.of("iron", 5), Map.of("pickaxe", 2));
        assertTrue(result.covered());
        assertEquals(Map.of("pickaxe", 1), result.substitutes());
    }

    @Test
    void waitsForOtherIngredients() {
        var result = Shortfall.of(NEEDS, Map.of("iron", 3), Map.of("pickaxe", 1));
        assertFalse(result.covered());
        assertEquals(Map.of("pickaxe", 1), result.substitutes());
    }

    @Test
    void leavesSubstitutesAloneWhenThePlainItemIsThere() {
        var result = Shortfall.of(NEEDS, Map.of("iron", 4, "pickaxe", 1), Map.of("pickaxe", 1));
        assertTrue(result.covered());
        assertTrue(result.substitutes().isEmpty());
    }

    @Test
    void mixesPlainAndSubstitutes() {
        var result = Shortfall.of(Map.of("bow", 3), Map.of("bow", 1), Map.of("bow", 5));
        assertTrue(result.covered());
        assertEquals(Map.of("bow", 2), result.substitutes());
    }

    @Test
    void notEnoughSubstitutes() {
        assertFalse(Shortfall.of(Map.of("bow", 3), Map.of(), Map.of("bow", 2)).covered());
    }
}
