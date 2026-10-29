package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.skill.Skill;
import com.shatter.praxis.skill.SkillDefinition;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.RegistryBuilder;

public class PraxisRegistries {

    public static final ResourceKey<Registry<Skill>> SKILL_KEY =
            ResourceKey.createRegistryKey(
                    ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "skill"));

    public static final ResourceKey<Registry<SkillDefinition>> SKILL_DEFINITION_KEY =
            ResourceKey.createRegistryKey(
                    ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "skill_definition"));

    public static final Registry<Skill> SKILL_REGISTRY =
            new RegistryBuilder<>(SKILL_KEY)
                    .sync(true) // Sync al cliente. NECESARIO PARA MULTIPLAYER
                    .create();
}