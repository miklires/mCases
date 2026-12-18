package io.github.miklires.mcases.casebox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import io.github.miklires.mcases.api.Rarity;
import java.util.List;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.Test;

class RewardSelectorTest {
    private static final RewardDefinition COMMON = new RewardDefinition("common", "Common", Rarity.COMMON, 90, "STONE", List.of());
    private static final RewardDefinition RARE = new RewardDefinition("rare", "Rare", Rarity.RARE, 10, "DIAMOND", List.of());
    private static final CaseDefinition CASE = new CaseDefinition("test", "Test", 5, List.of(COMMON, RARE));

    @Test void weightedSelectionUsesConfiguredWeights() {
        assertEquals(COMMON, new RewardSelector(new FixedRandom(0.89)).select(CASE, 0));
        assertEquals(RARE, new RewardSelector(new FixedRandom(0.91)).select(CASE, 0));
    }

    @Test void pityRestrictsSelectionToEligibleRewards() {
        assertEquals(RARE, new RewardSelector(new FixedRandom(0)).select(CASE, 4));
    }

    @Test void veryLargeFiniteWeightsDoNotOverflowSamplingOrPreview() {
        var a = new RewardDefinition("a", "A", Rarity.COMMON, Double.MAX_VALUE, "STONE", List.of());
        var b = new RewardDefinition("b", "B", Rarity.RARE, Double.MAX_VALUE, "DIAMOND", List.of());
        var definition = new CaseDefinition("large", "Large", 0, List.of(a, b));
        assertEquals(0.5, definition.rewardChances().get(a.id()).doubleValue());
        assertEquals(0.5, definition.rewardChances().get(b.id()).doubleValue());
        assertEquals(a, new RewardSelector(new FixedRandom(0.49)).select(definition, 0));
        assertEquals(b, new RewardSelector(new FixedRandom(0.51)).select(definition, 0));
    }

    @Test void pityThresholdStillAppliesAtMaximumCount() {
        assertEquals(RARE, new RewardSelector(new FixedRandom(0)).select(CASE, Integer.MAX_VALUE));
    }

    private record FixedRandom(double value) implements RandomGenerator {
        @Override public long nextLong() { return (long) (value * Long.MAX_VALUE); }
        @Override public double nextDouble(double bound) {
            if (!(bound > 0) || !Double.isFinite(bound)) throw new IllegalArgumentException("Invalid bound");
            return value * bound;
        }
    }
}
