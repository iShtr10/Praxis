package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.skill.Skill;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class PraxisSkills {

    public static final DeferredRegister<Skill> SKILLS =
            DeferredRegister.create(PraxisRegistries.SKILL_KEY, Praxis.MOD_ID);

    public static final DeferredHolder<Skill, Skill> MINING = SKILLS.register("mining", Skill::new);
    public static final DeferredHolder<Skill, Skill> WOODCUTTING = SKILLS.register("woodcutting", Skill::new);
    public static final DeferredHolder<Skill, Skill> FARMING = SKILLS.register("farming", Skill::new);
    public static final DeferredHolder<Skill, Skill> COMBAT = SKILLS.register("combat", Skill::new);
    public static final DeferredHolder<Skill, Skill> FISHING = SKILLS.register("fishing", Skill::new);
    public static final DeferredHolder<Skill, Skill> EXPLORATION = SKILLS.register("exploration", Skill::new);
    public static final DeferredHolder<Skill, Skill> PROTECTION = SKILLS.register("protection", Skill::new);
    public static final DeferredHolder<Skill, Skill> ARCHERY = SKILLS.register("archery", Skill::new);
}