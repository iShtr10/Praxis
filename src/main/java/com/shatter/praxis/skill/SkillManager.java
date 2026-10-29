package com.shatter.praxis.skill;

import com.shatter.praxis.registry.PraxisAttachments;
import net.minecraft.server.level.ServerPlayer;

public class SkillManager {

    public static long getXp(ServerPlayer player, Skill skill) {
        return player.getData(PraxisAttachments.PLAYER_SKILLS).getXp(skill);
    }

    public static void addXp(ServerPlayer player, Skill skill, long amount) {
        PlayerSkills skills = player.getData(PraxisAttachments.PLAYER_SKILLS);
        skills.addXp(skill, amount);

        // Reasignar el dato fuerza el guardado y la sincronizacion al cliente
        player.setData(PraxisAttachments.PLAYER_SKILLS, skills);
    }
}