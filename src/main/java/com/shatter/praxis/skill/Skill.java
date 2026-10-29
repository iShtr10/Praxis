package com.shatter.praxis.skill;

import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import com.shatter.praxis.registry.PraxisRegistries;

public class Skill {

    private final int color;

    /** @param color color RGB de la skill, por ejemplo 0xE0483E*/
    public Skill(int color) {
        this.color = color;
    }

    public int getColor() {
        return color;
    }

    // ID registrado de esta skill, por ejemplo praxis:mining
    public ResourceLocation getId() {
        return PraxisRegistries.SKILL_REGISTRY.getKey(this);
    }

    // Clave de traduccion, por ejemplo skill.praxis.mining
    public String getDescriptionId() {
        return Util.makeDescriptionId("skill", getId());
    }

    public Component getDisplayName() {
        return Component.translatable(getDescriptionId())
                .withStyle(style -> style.withColor(TextColor.fromRgb(color)));
    }
}
