package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.buff.BreakSpeedBuff;
import com.shatter.praxis.buff.Buff;
import com.shatter.praxis.buff.BuffManager;
import com.shatter.praxis.registry.PraxisRegistries;
import com.shatter.praxis.registry.PraxisSkills;
import com.shatter.praxis.skill.SkillManager;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class BreakSpeedHandler {

    private static long lastLog = 0L; // TEMPORAL

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        ItemStack tool = player.getMainHandItem();
        BlockState state = event.getState();

        // TEMPORAL: diagnóstico, como máximo una vez por segundo
        long now = System.currentTimeMillis();
        if (now - lastLog > 1000) {
            lastLog = now;
            System.out.println("[Praxis] BreakSpeed " + (player.level().isClientSide ? "CLIENTE" : "SERVIDOR")
                    + " | herramienta=" + tool.getItem()
                    + " | puede picar=" + tool.canPerformAction(ItemAbilities.PICKAXE_DIG)
                    + " | bloque=" + state.getBlock()
                    + " | minable con pico=" + state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                    + " | velocidad=" + event.getNewSpeed()
                    + " | nivel de Mining=" + SkillManager.getLevel(player, PraxisSkills.MINING.get()));
            for (Buff buff : PraxisRegistries.BUFF_REGISTRY) {
                if (buff instanceof BreakSpeedBuff) {
                    System.out.println("   " + buff.getId() + " -> valor=" + BuffManager.getValue(player, buff));
                }
            }
        }

        float speed = event.getNewSpeed();

        for (Buff buff : PraxisRegistries.BUFF_REGISTRY) {
            if (buff instanceof BreakSpeedBuff breakSpeed && breakSpeed.appliesTo(tool, state)) {
                speed *= (float) (1.0 + BuffManager.getValue(player, buff));
            }
        }

        event.setNewSpeed(speed);
    }
}