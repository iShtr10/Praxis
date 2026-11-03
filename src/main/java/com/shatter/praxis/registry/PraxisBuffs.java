package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.buff.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.w3c.dom.ranges.Range;

public class PraxisBuffs {

    public static final DeferredRegister<Buff> BUFFS =
            DeferredRegister.create(PraxisRegistries.BUFF_KEY, Praxis.MOD_ID);

    private static final double LUCK_PER_PERCENT = 0.3;

    // Exploration: +% sobre la velocidad base del jugador
    public static final DeferredHolder<Buff, AttributeBuff> MOVEMENT_SPEED =
            BUFFS.register("movement_speed", () -> new AttributeBuff(
                    Attributes.MOVEMENT_SPEED,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE,
                    1.0));

    // Fishing: el valor del JSON es una fraccion (0.01 == 1%) y se convierte a puntos de suerte
    public static final DeferredHolder<Buff, AttributeBuff> FISHING_LUCK =
            BUFFS.register("fishing_luck", () -> new AttributeBuff(
                    Attributes.LUCK,
                    AttributeModifier.Operation.ADD_VALUE,
                    LUCK_PER_PERCENT * 100.0));

    // Mining: pico en la mano y bloque minable con pico
    public static final DeferredHolder<Buff, BreakSpeedBuff> MINING_SPEED =
            BUFFS.register("mining_speed", () -> new BreakSpeedBuff(
                    ItemAbilities.PICKAXE_DIG,
                    BlockTags.MINEABLE_WITH_PICKAXE));

    // Woodcutting: hacha en la mano y bloque del tag de hacha
    public static final DeferredHolder<Buff, BreakSpeedBuff> WOODCUTTING_SPEED =
            BUFFS.register("woodcutting_speed", () -> new BreakSpeedBuff(
                    ItemAbilities.AXE_DIG,
                    BlockTags.MINEABLE_WITH_AXE));

    public static final TagKey<Item> MELEE_WEAPONS =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "melee_weapons"));

    // Combat: puntos de daño extra
    public static final DeferredHolder<Buff, HeldItemAttributeBuff> COMBAT_DAMAGE =
            BUFFS.register("combat_damage", () -> new HeldItemAttributeBuff(
                    Attributes.ATTACK_DAMAGE,
                    AttributeModifier.Operation.ADD_VALUE,
                    1.0,
                    MELEE_WEAPONS));

    // Combat: +% sobre la velocidad total del arma
    public static final DeferredHolder<Buff, HeldItemAttributeBuff> COMBAT_ATTACK_SPEED =
            BUFFS.register("combat_attack_speed", () -> new HeldItemAttributeBuff(
                    Attributes.ATTACK_SPEED,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                    1.0,
                    MELEE_WEAPONS));

    public static final TagKey<Item> RANGED_WEAPONS =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(Praxis.MOD_ID, "ranged_weapons"));

    // Archery: puntos de daño extra por flecha
    public static final DeferredHolder<Buff, RangedBuff> ARROW_DAMAGE =
            BUFFS.register("arrow_damage", () -> new RangedBuff(RANGED_WEAPONS));

    // Archery: fraccion de la proteccion de la armadura que se ignora.
    public static final DeferredHolder<Buff, RangedBuff> ARMOR_PENETRATION =
            BUFFS.register("armor_penetration", () -> new RangedBuff(RANGED_WEAPONS));
}