package com.shatter.praxis.skill;

import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import com.shatter.praxis.registry.PraxisRegistries;

public class Skill {

    // ID registrado de esta skill, por ejemplo praxis:mining
    public ResourceLocation getId() {
        return PraxisRegistries.SKILL_REGISTRY.getKey(this);
    }

    // Clave de traduccion, por ejemplo skill.praxis.mining
    public String getDescriptionId() {
        return Util.makeDescriptionId("skill", getId());
    }

    public Component getDisplayName() {
        return  Component.translatable(getDescriptionId());
    }
}
