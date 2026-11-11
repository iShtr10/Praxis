package com.shatter.praxis.tier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shatter.praxis.registry.PraxisRegistries;
import net.minecraft.core.RegistryAccess;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public record TierDefinition(Optional<Integer> knowledgeRequired) {

    public static final Codec<TierDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 100_000_000).optionalFieldOf("knowledge_required")
                    .forGetter(TierDefinition::knowledgeRequired)).apply(instance, TierDefinition::new));

    @Nullable
    public static TierDefinition get(RegistryAccess access, Tier tier) {
        return access.registry(PraxisRegistries.TIER_DEFINITION_KEY)
                .map(registry -> registry.get(tier.id()))
                .orElse(null);
    }
}