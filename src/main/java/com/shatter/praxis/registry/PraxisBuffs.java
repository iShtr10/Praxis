package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.buff.Buff;
import net.neoforged.neoforge.registries.DeferredRegister;

import javax.swing.*;

public class PraxisBuffs {

    public static final DeferredRegister<Buff> BUFFS =
            DeferredRegister.create(PraxisRegistries.BUFF_KEY, Praxis.MOD_ID);

    // Los buffos se registran acá a medida que se implementan, con una línea cada uno:
    // public static final DeferredHolder<Buff, MovementSpeedBuff> MOVEMENT_SPEED =
    //         BUFFS.register("movement_speed", () -> new MovementSpeedBuff());
}