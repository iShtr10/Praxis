package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.skill.ProtectionXp;
import com.shatter.praxis.tier.ItemKnowledge;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class ShieldKnowledgeHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!player.isBlocking()) return;
        if (player.isCreative()) return;
        if (!(event.getDamageSource().getEntity() instanceof Enemy)) return;


        float blocked = event.getBlockedDamage();
        if (blocked <= 0f) return;

        ItemKnowledge.awardMilli(player, findShield(player), ProtectionXp.milliXpFor(blocked));
    }

    private static ItemStack findShield(ServerPlayer player) {
        ItemStack inUse = player.getItemInHand(player.getUsedItemHand());
        if (inUse.has(DataComponents.BLOCKS_ATTACKS)) {
            return inUse;
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = player.getItemInHand(hand);
            if (held.has(DataComponents.BLOCKS_ATTACKS)) {
                return held;
            }
        }
        return ItemStack.EMPTY;
    }
}