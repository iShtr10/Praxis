package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.skill.Skill;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class PraxisSkills {

    private static final int GOLD   = 0xFFC93C;
    private static final int SILVER = 0xE4E8EE;
    private static final int BRONZE = 0xD98A4E;

    public static final DeferredRegister<Skill> SKILLS =
            DeferredRegister.create(PraxisRegistries.SKILL_KEY, Praxis.MOD_ID);

    public static final DeferredHolder<Skill, Skill> MINING         = SKILLS.register("mining",         () -> new Skill(0x45D3C6, BRONZE));
    public static final DeferredHolder<Skill, Skill> WOODCUTTING    = SKILLS.register("woodcutting",    () -> new Skill(0xC68D53, SILVER));
    public static final DeferredHolder<Skill, Skill> FARMING        = SKILLS.register("farming",        () -> new Skill(0x86C553, SILVER));
    public static final DeferredHolder<Skill, Skill> COMBAT         = SKILLS.register("combat",         () -> new Skill(0xC63950, GOLD));
    public static final DeferredHolder<Skill, Skill> FISHING        = SKILLS.register("fishing",        () -> new Skill(0x3DB8E8, GOLD));
    public static final DeferredHolder<Skill, Skill> EXPLORATION    = SKILLS.register("exploration",    () -> new Skill(0xE8B93A, SILVER));
    public static final DeferredHolder<Skill, Skill> PROTECTION     = SKILLS.register("protection",     () -> new Skill(0x6484E7, BRONZE));
    public static final DeferredHolder<Skill, Skill> ARCHERY        = SKILLS.register("archery",        () -> new Skill(0xB06AE8, GOLD));
    public static final DeferredHolder<Skill, Skill> VITALITY       = SKILLS.register("vitality",       () -> new Skill(0xFF1A2E, SILVER));
    public static final DeferredHolder<Skill, Skill> SWIMMING       = SKILLS.register("swimming",       () -> new Skill(0x00D9FF, GOLD));
    public static final DeferredHolder<Skill, Skill> ALCHEMY        = SKILLS.register("alchemy",        () -> new Skill(0xA900DD, BRONZE));
    public static final DeferredHolder<Skill, Skill> ENCHANTER      = SKILLS.register("enchanter",      () -> new Skill(0xE700B5, SILVER));
}