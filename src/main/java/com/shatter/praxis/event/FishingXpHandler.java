package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisSkills;
import com.shatter.praxis.skill.FishingXp;
import com.shatter.praxis.skill.SkillManager;
import com.shatter.praxis.tier.ItemKnowledge;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class FishingXpHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onItemFished(ItemFishedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.isCreative()) return;

        long xp = FishingXp.xpFor(event.getDrops());
        SkillManager.awardXp(player, PraxisSkills.FISHING.get(), xp);
        ItemKnowledge.awardXp(player, findRod(player), xp);
    }

    private static ItemStack findRod(ServerPlayer player) {
        ItemStack main = player.getMainHandItem();
        if (main.canPerformAction(ItemAbilities.FISHING_ROD_CAST)) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        return off.canPerformAction(ItemAbilities.FISHING_ROD_CAST) ? off : ItemStack.EMPTY;
    }
}