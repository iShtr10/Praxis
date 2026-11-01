package com.shatter.praxis.skill;

import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class XpRemainders {

    public static final int UNITS_PER_XP = 1000;

    public static final Codec<XpRemainders> CODEC =
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT)
                    .xmap(data -> new XpRemainders(data), XpRemainders::asMap);

    private final Map<ResourceLocation, Integer> remainders;

    public XpRemainders() {
        this.remainders = new HashMap<>();
    }

    public XpRemainders(Map<ResourceLocation, Integer> data) {
        this.remainders = new HashMap<>(data); // copia mutable
    }

    public Map <ResourceLocation, Integer> asMap() {
        return Map.copyOf(remainders);
    }

    public long add(Skill skill, long units) {
        ResourceLocation id = skill.getId();
        long total = remainders.getOrDefault(id, 0) + units;
        remainders.put(id, (int) (total % UNITS_PER_XP));
        return total / UNITS_PER_XP;
    }

    //Descarta los decimales acumulados por una skill.
    //Al ejecutar el comando /praxis skills <skill> reset
    //se ejecuta esta funcion.
    public void clear(Skill skill) {
        remainders.remove(skill.getId());
    }
}
