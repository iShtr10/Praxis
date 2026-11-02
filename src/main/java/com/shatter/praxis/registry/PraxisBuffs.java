package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.buff.AttributeBuff;
import com.shatter.praxis.buff.Buff;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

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
}