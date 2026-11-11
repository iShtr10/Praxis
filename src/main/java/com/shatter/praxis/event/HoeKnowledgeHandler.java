package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.ItemKnowledge;
import com.shatter.praxis.tier.ItemKnowledgeXp;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class HoeKnowledgeHandler {

    @SubscribeEvent
    public static void onToolModification(BlockEvent.BlockToolModificationEvent event) {
        if (event.isSimulated()) return;
        if (event.getItemAbility() != ItemAbilities.HOE_TILL) return;
        if (!(event.getContext().getPlayer() instanceof ServerPlayer player)) return;
        if (!event.getFinalState().is(Blocks.FARMLAND)) return;
        /*
         -NO BORRAR-
         NeoForge dispara este evento aunque no se pueda arar (por ejemplo con un bloque
         encima). Sin esta verificacion se farmearia Knowledge haciendo clic derecho sin arar nada.
         */
        if (!event.getLevel().getBlockState(event.getPos().above()).isAir()) return;

        ItemStack hoe = event.getContext().getItemInHand();
        ItemKnowledge.awardXp(player, hoe, ItemKnowledgeXp.HOE_TILL_XP);
    }
}