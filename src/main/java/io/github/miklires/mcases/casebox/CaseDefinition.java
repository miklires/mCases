package io.github.miklires.mcases.casebox;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record CaseDefinition(String id, String displayName, int pityThreshold, List<RewardDefinition> rewards) {
    public Map<String, Double> rewardChances() {
        double largest = maximumWeight(rewards);
        double total = scaledTotal(rewards, largest);
        Map<String, Double> chances = new LinkedHashMap<>();
        for (RewardDefinition reward : rewards) {
            chances.put(reward.id(), (reward.weight() / largest) / total);
        }
        return Map.copyOf(chances);
    }

    static double maximumWeight(List<RewardDefinition> pool) {
        return pool.stream().mapToDouble(RewardDefinition::weight).max().orElseThrow();
    }

    static double scaledTotal(List<RewardDefinition> pool, double largest) {
        return pool.stream().mapToDouble(reward -> reward.weight() / largest).sum();
    }

    public CaseDefinition {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Case id is blank");
        if (pityThreshold < 0) throw new IllegalArgumentException("Pity threshold cannot be negative");
        rewards = List.copyOf(rewards);
        if (rewards.isEmpty()) throw new IllegalArgumentException("Case needs at least one reward");
        long distinct = rewards.stream().map(RewardDefinition::id).distinct().count();
        if (distinct != rewards.size()) throw new IllegalArgumentException("Duplicate reward id in " + id);
        if (pityThreshold > 0 && rewards.stream().noneMatch(r -> r.rarity().isPityEligible())) {
            throw new IllegalArgumentException("Pity is enabled but no eligible reward exists");
        }
    }
}
