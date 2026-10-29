package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisSkills;
import com.shatter.praxis.skill.MiningXp;
import com.shatter.praxis.skill.Skill;
import com.shatter.praxis.skill.SkillManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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

    //Placeholder para pruebas
    private static final long MINING_XP_PER_BLOCK = 10;

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        if (player.isCreative()) return;

        ItemStack tool = player.getMainHandItem();

        //Pico en mano y bloque minable con pico
        if (tool.canPerformAction(ItemAbilities.PICKAXE_DIG)
                && !hasSilkTouch(player, tool)
                && event.getLevel() instanceof ServerLevel level) {

            BlockState state = event.getState();
            long xp = MiningXp.xpFor(event.getState());
            if (xp > 0 && !dropsItself(level, event.getPos(), state, player, tool)) {
                giveXp(player, PraxisSkills.MINING.get(), xp);
            }
        }
    }

    private static void giveXp(ServerPlayer player, Skill skill, long amount) {
        SkillManager.addXp(player, skill, amount);

        MutableComponent message = Component.empty()
                .append(skill.getDisplayName())
                .append(Component.literal(
                        " | XP: " + SkillManager.getXp(player, skill)
                        + " | Nivel: " + SkillManager.getLevel(player, skill))
                        .withStyle(ChatFormatting.GRAY));

        if (SkillManager.isMaxLevel(player, skill)) {
            message.append(Component.literal(" (MAX)").withStyle(ChatFormatting.GOLD));
        }

        player.displayClientMessage(message, true);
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