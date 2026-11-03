package com.shatter.praxis.buff;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;

/*
* Buffo que acelera la rotura de ciertos bloques con cierta herramienta.
* No modifica ningún atributo: el valor se lee al romper (ver BreakSpeedHandler).
*/
public class BreakSpeedBuff extends Buff {

    private final ItemAbility toolAbility;
    private final TagKey<Block> blocks;

    /**
     * @param toolAbility habilidad que tiene que tener la herramienta en la mano (pico, hacha...);
     *                    cubre también las herramientas de otros mods
     * @param blocks      tag de los bloques a los que se aplica
     */
    public BreakSpeedBuff(ItemAbility toolAbility, TagKey<Block> blocks) {
        this.toolAbility = toolAbility;
        this.blocks = blocks;
    }

    public boolean appliesTo(ItemStack tool, BlockState state) {
        return tool.canPerformAction(toolAbility) && state.is(blocks);
    }
}