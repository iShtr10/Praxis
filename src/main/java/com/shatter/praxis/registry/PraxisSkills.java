package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.skill.Skill;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class PraxisSkills {

    public static final DeferredRegister<Skill> SKILLS =
            DeferredRegister.create(PraxisRegistries.SKILL_KEY, Praxis.MOD_ID);

    public static final DeferredHolder<Skill, Skill> MINING         = SKILLS.register("mining",         () -> new Skill(0x2EC4B6));
    public static final DeferredHolder<Skill, Skill> WOODCUTTING    = SKILLS.register("woodcutting",    () -> new Skill(0xB5793C));
    public static final DeferredHolder<Skill, Skill> FARMING        = SKILLS.register("farming",        () -> new Skill(0x7BC043));
    public static final DeferredHolder<Skill, Skill> COMBAT         = SKILLS.register("combat",         () -> new Skill(0x8C1D2F));
    public static final DeferredHolder<Skill, Skill> FISHING        = SKILLS.register("fishing",        () -> new Skill(0x3DB8E8));
    public static final DeferredHolder<Skill, Skill> EXPLORATION    = SKILLS.register("exploration",    () -> new Skill(0xE8B93A));
    public static final DeferredHolder<Skill, Skill> PROTECTION     = SKILLS.register("protection",     () -> new Skill(0x4A6FE3));
    public static final DeferredHolder<Skill, Skill> ARCHERY        = SKILLS.register("archery",        () -> new Skill(0xB06AE8));
    public static final DeferredHolder<Skill, Skill> VITALITY       = SKILLS.register("vitality",       () -> new Skill(0xFF1A2E));
}