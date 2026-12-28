package com.shatter.praxis.advancement;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.ItemKnowledge;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class PraxisAdvancements {

    public static final String TIERING = "tiering";
    public static final String DOOMSCROLLING = "doomscrolling";
    public static final String TIER_MAXXING = "tier_maxxing";

    private PraxisAdvancements() {}

    public static void award(ServerPlayer player, String name) {
        AdvancementHolder holder = player.level().getServer().getAdvancements()
                .get(Identifier.fromNamespaceAndPath(Praxis.MOD_ID, name));
        if (holder != null) {
            player.getAdvancements().award(holder, "done");
        }
    }

    public static void checkItemKnowledge(ServerPlayer player, ItemStack stack) {
        if (ItemKnowledge.isReady(player.level().registryAccess(), stack)) {
            award(player, TIER_MAXXING);
        }
    }
}

