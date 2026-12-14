package io.vasuvo.minetoriogear;

import java.util.HashMap;
import java.util.Map;

/**
 * What a recipe still lacks, and whether substitutes cover it.
 *
 * @param substitutes how many substitutes to use per ingredient
 * @param covered     whether the recipe is complete with them
 */
record Shortfall<T>(Map<T, Integer> substitutes, boolean covered) {

    static <T> Shortfall<T> of(Map<T, Integer> needs, Map<?, Integer> stock, Map<T, Integer> available) {
        Map<T, Integer> use = new HashMap<>();
        boolean covered = true;
        for (Map.Entry<T, Integer> need : needs.entrySet()) {
            int have = stock.containsKey(need.getKey()) ? stock.get(need.getKey()) : 0;
            int missing = need.getValue() - have;
            if (missing <= 0) {
                continue;
            }
            int substitutes = Math.min(missing, available.getOrDefault(need.getKey(), 0));
            if (substitutes > 0) {
                use.put(need.getKey(), substitutes);
            }
            covered &= substitutes == missing;
        }
        return new Shortfall<>(use, covered);
    }
}
