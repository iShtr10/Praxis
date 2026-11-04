package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.buff.BuffManager;
import com.shatter.praxis.registry.PraxisBuffs;
import com.shatter.praxis.skill.FarmingXp;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
@EventBusSubscriber(modid = Praxis.MOD_ID)
public class CropDropsHandler {

    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer player)) return;
        if (!isHarvest(event)) return;

        double chance = BuffManager.getValue(player, PraxisBuffs.HARVEST_FORTUNE.get());
        if (chance <= 0.0) return;

        double roll = player.getRandom().nextDouble();
        boolean proc = roll < chance;

        if (proc) {
            for (ItemEntity drop : event.getDrops()) {
                ItemStack stack = drop.getItem();
                if (stack.is(Tags.Items.SEEDS)) continue;

                drop.setItem(stack.copyWithCount(stack.getCount() + 1));
                break;
            }
        }
    }

    private static boolean isHarvest(BlockDropsEvent event) {
        BlockState state = event.getState();
        if (FarmingXp.isMatureCrop(state)) return  true;
        return state.is(Blocks.MELON) && !hasSilkTouch(event.getLevel(), event.getTool());
    }

    private static boolean hasSilkTouch(ServerLevel level, ItemStack tool) {
        Holder<Enchantment> silkTouch = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SILK_TOUCH);
        return EnchantmentHelper.getItemEnchantmentLevel(silkTouch, tool) > 0;
    }
}