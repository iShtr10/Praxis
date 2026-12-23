package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisSkills;
import com.shatter.praxis.skill.MiningXp;
import com.shatter.praxis.skill.WoodcuttingXp;
import com.shatter.praxis.skill.FarmingXp;
import com.shatter.praxis.skill.SkillManager;
import com.shatter.praxis.skill.Harvests;
import com.shatter.praxis.tier.ItemKnowledge;
import com.shatter.praxis.tier.ItemKnowledgeXp;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid =Praxis.MOD_ID)
public class BlockBreakXpHandler {

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        if (player.isCreative()) return;

        ItemStack tool = player.getMainHandItem();
        BlockState state = event.getState();

        //Pico en mano y bloque minable con pico (sin Silk Touch)
        if (tool.canPerformAction(ItemAbilities.PICKAXE_DIG)
                && !hasSilkTouch(player, tool)
                && event.getLevel() instanceof ServerLevel level) {

            long xp = MiningXp.xpFor(event.getState());
            if (xp > 0 && !dropsItself(level, event.getPos(), state, player, tool)) {
                SkillManager.awardXp(player, PraxisSkills.MINING.get(), xp);
                ItemKnowledge.awardXp(player, tool, xp);
            }
        }

        // Pico en mano y bloque mineacle con pico (con Silk touch)
        if (tool.canPerformAction(ItemAbilities.PICKAXE_DIG)
                && state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                && hasSilkTouch(player, tool)) {
            ItemKnowledge.awardMilli(player, tool, ItemKnowledgeXp.SILK_PICKAXE_BLOCK_MILLI);
        }

        // Hacha en mano y bloque que se pueda talar
        if (tool.canPerformAction(ItemAbilities.AXE_DIG)) {
            long xp = WoodcuttingXp.xpFor(state);
            if (xp > 0) {
                SkillManager.awardXp(player, PraxisSkills.WOODCUTTING.get(), xp);
                ItemKnowledge.awardXp(player, tool, xp);
            }
        }

        // Pala en mano y bloque que se rompe con pala
        if (tool.canPerformAction(ItemAbilities.SHOVEL_DIG)
        && state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            ItemKnowledge.awardMilli(player, tool, ItemKnowledgeXp.SHOVEL_BLOCK_MILLI);
        }

        long farmingXp = FarmingXp.cropXp(state);

        if (farmingXp == 0L && Harvests.isMelon(state) && !hasSilkTouch(player, tool)) {
            farmingXp = FarmingXp.harvestXp();
        }
        if (farmingXp > 0) {
            SkillManager.awardXp(player, PraxisSkills.FARMING.get(), farmingXp);
        }
    }

    /*
     -NO BORRAR-
     hasSilkTouch existe para evitar el farmeo infinito de Knowledge
    */
    private static boolean hasSilkTouch(ServerPlayer player, ItemStack tool) {
        Holder<Enchantment> silkTouch = player.level().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SILK_TOUCH);
        return EnchantmentHelper.getItemEnchantmentLevel(silkTouch, tool) > 0;
    }

    /*
     -NO BORRAR-
     dropsItself se usa para verificar si un mineral dropea el bloque del ore
     espécialmente usado para bloquear el farmeo de Knowledge mediante ancient_debris
     u otros ores de diferentes mods
     */
    private static boolean dropsItself(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player, ItemStack tool) {

        Item self = state.getBlock().asItem();
        for (ItemStack drop : Block.getDrops(state, level, pos, level.getBlockEntity(pos), player, tool)) {
            if (drop.is(self)) return  true;
        }
        return false;
    }
}