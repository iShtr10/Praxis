package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.advancement.PraxisAdvancements;
import com.shatter.praxis.item.TierGemItem;
import com.shatter.praxis.item.TierScrollItem;
import com.shatter.praxis.registry.PraxisDataComponents;
import com.shatter.praxis.tier.ItemTiers;
import com.shatter.praxis.tier.Tier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AnvilCraftEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class AnvilAdvancementHandler {

    @SubscribeEvent
    public static void onAnvilCraft(AnvilCraftEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (!ItemTiers.canHaveTier(left)) return;

        Tier current = ItemTiers.get(left);

        if (right.getItem() instanceof TierGemItem gem && gem.getTier() == Tier.I && current == null) {
            PraxisAdvancements.award(player, PraxisAdvancements.TIERING);
        }
        if (right.getItem() instanceof TierScrollItem scroll
                && (current == null || scroll.getTier().level() > current.level())) {
            PraxisAdvancements.award(player, PraxisAdvancements.DOOMSCROLLING);
        }
    }
}