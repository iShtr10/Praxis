package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.buff.BuffManager;
import com.shatter.praxis.registry.PraxisBuffs;
import com.shatter.praxis.registry.PraxisSkills;
import com.shatter.praxis.skill.FarmingXp;
import com.shatter.praxis.skill.SkillManager;
import com.shatter.praxis.skill.Harvests;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class BerryHarvestHandler {

    private record Pending(ServerPlayer player, BlockPos pos, long tick) { }

    private static Pending pending = null;

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        pending = null;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.isCreative()) return;

        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!Harvests.isRipeBerryPlant(state)) return;

        pending = new Pending(player, event.getPos(), event.getLevel().getGameTime());
    }

    @SubscribeEvent
    public static void onItemJoin(EntityJoinLevelEvent event) {
        Pending harvest = pending;
        if (harvest == null) return;
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof ItemEntity drop)) return;

        ItemStack stack = drop.getItem();
        if (!stack.is(Items.SWEET_BERRIES) && !stack.is(Items.GLOW_BERRIES)) return;
        if (event.getLevel().getGameTime() != harvest.tick()) return;
        if (drop.blockPosition().distSqr(harvest.pos()) > 4) return;

        pending = null;
        ServerPlayer player = harvest.player();
        SkillManager.awardXp(player, PraxisSkills.FARMING.get(), FarmingXp.harvestXp());

        double chance = BuffManager.getValue(player, PraxisBuffs.HARVEST_FORTUNE.get());
        if (chance <= 0.0) return;

        double roll = player.getRandom().nextDouble();// TEMPORAL
        boolean proc = roll < chance;
        if (proc) {
            // +1 baya, aparte de lo que suelta la planta
            drop.setItem(stack.copyWithCount(stack.getCount() + 1));
        }

        // TEMPORAL: diagnostico
        System.out.println("[Praxis] COSECHA CLIC | " + stack.getItem()
                + " | probabilidad=" + chance + " | tirada=" + roll
                + " | extra=" + proc);
    }
}