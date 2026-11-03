package com.shatter.praxis.buff;

import com.shatter.praxis.registry.PraxisRegistries;
import com.shatter.praxis.skill.Skill;
import com.shatter.praxis.skill.SkillDefinition;
import com.shatter.praxis.skill.SkillManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class BuffManager {

    private BuffManager() {}

    /*
    * Valor actual de un buffo para el jugador: la suma de lo que aporta cada skill que lo declara.
    * Funciona también en el cliente, porque la XP y las definiciones están sincronizadas.
    */
    public static double getValue(Player player, Buff buff) {

        ResourceLocation id = buff.getId();
        if (id == null) return 0.0;

        double total = 0.0;
        for (Skill skill : PraxisRegistries.SKILL_REGISTRY) {
            SkillDefinition def = SkillManager.getDefinition(player, skill);
            if (def == null) continue;

            int level = def.levelForXp(SkillManager.getXp(player, skill));
            for (BuffDefinition entry : def.buffs()) {
                if (entry.buff().equals(id)) {
                    total += entry.valueAt(level);
                }
            }
        }

        return total;
    }

    public static void refresh(ServerPlayer player) {
        for (Buff buff : PraxisRegistries.BUFF_REGISTRY) {
            buff.apply(player, getValue(player, buff));
        }
    }

    public static void refreshHeldItemBuffs(ServerPlayer player) {

        for (Buff buff : PraxisRegistries.BUFF_REGISTRY) {
            if (buff.dependsOnMainHand()) {
                buff.apply(player, getValue(player, buff));
            }
        }
    }
}