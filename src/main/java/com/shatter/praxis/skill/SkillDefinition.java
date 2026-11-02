package com.shatter.praxis.skill;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shatter.praxis.buff.Buff;
import com.shatter.praxis.buff.BuffDefinition;

import java.util.List;

public record SkillDefinition(int maxLevel, double base, double exponent, List<BuffDefinition> buffs) {

    public static final Codec<SkillDefinition> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.intRange(1, 1000).fieldOf("max_level").forGetter(SkillDefinition::maxLevel),
                    Codec.doubleRange(0.0001, 1_000_000).fieldOf("base").forGetter(SkillDefinition::base),
                    Codec.doubleRange(0.1, 10).fieldOf("exponent").forGetter(SkillDefinition::exponent),
                    BuffDefinition.CODEC.listOf().optionalFieldOf("buffs", List.of()).forGetter(SkillDefinition::buffs)
            ).apply(instance, SkillDefinition::new));

    // XP total necesaria para alcanzar el nivel dado
    public long xpForLevel(int level) {
        if (level <= 0) return 0L;
        return (long) Math.ceil(base * Math.pow(level, exponent));
    }

    // XP para alcanzar el nivel maximo
    public long maxXp() {
        return xpForLevel(maxLevel);
    }

    public int levelForXp(long xp) {
        if (xp <= 0) return 0;

        int level = (int) Math.floor(Math.pow(xp / base, 1.0 / exponent));
        level = Math.max(0, Math.min(level, maxLevel));

        while (level < maxLevel && xpForLevel(level + 1) <= xp) level++;
        while (level > 0 && xpForLevel(level) > xp) level--;

        return level;
    }
}
