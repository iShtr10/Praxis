package com.shatter.praxis.skill;

import com.shatter.praxis.registry.PraxisAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class KnowledgeManager {

    private KnowledgeManager() {}

    public static long get(Player player) {
        return player.getData(PraxisAttachments.PLAYER_KNOWLEDGE).getWhole();
    }

    public static long getMilli(Player player) {
        return player.getData(PraxisAttachments.PLAYER_KNOWLEDGE).getMilli();
    }

    public static void addMilli(ServerPlayer player, long milli) {
        if (milli == 0) return;

        PlayerKnowledge knowledge = player.getData(PraxisAttachments.PLAYER_KNOWLEDGE);
        knowledge.addMilli(milli);
        player.setData(PraxisAttachments.PLAYER_KNOWLEDGE, knowledge);
    }

    public static void setMilli(ServerPlayer player, long milli) {
        player.setData(PraxisAttachments.PLAYER_KNOWLEDGE, new PlayerKnowledge(milli));
    }

    public static void awardFromSkillXp(ServerPlayer player, long appliedXp, long overflowXp) {
        long milli = 0L;

        if (overflowXp > 0) {
            milli += KnowledgeXp.milliFor(overflowXp);
        }
        if (appliedXp > 0 && player.getRandom().nextFloat() < KnowledgeXp.CHANCE_BELOW_MAX) {
            milli += KnowledgeXp.milliFor(appliedXp);
        }
        if (milli <= 0) return;

        addMilli(player, milli);
    }
}