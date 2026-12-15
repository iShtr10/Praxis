package com.shatter.praxis.tier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shatter.praxis.registry.PraxisRegistries;
import net.minecraft.core.RegistryAccess;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public record TierDefinition(Optional<Integer> knowledgeRequired,
                             Optional<Integer> upgradeCost,
                             Optional<Double> initialChance) {

    public static final Codec<TierDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 100_000_000).optionalFieldOf("knowledge_required")
                    .forGetter(TierDefinition::knowledgeRequired),
            Codec.intRange(1, 100).optionalFieldOf("upgrade_cost")
                    .forGetter(TierDefinition::upgradeCost),
            Codec.doubleRange(0.0, 1.0).optionalFieldOf("initial_chance")
                    .forGetter(TierDefinition::initialChance)
            ).apply(instance, TierDefinition::new));

    @Nullable
    public static TierDefinition get(RegistryAccess access, Tier tier) {
        return access.lookup(PraxisRegistries.TIER_DEFINITION_KEY)
                .map(registry -> registry.getValue(tier.id()))
                .orElse(null);
    }
}