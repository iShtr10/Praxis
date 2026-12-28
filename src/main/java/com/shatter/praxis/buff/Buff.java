package com.shatter.praxis.buff;

import com.shatter.praxis.registry.PraxisRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public abstract class Buff {

    public Identifier getId() {
        return PraxisRegistries.BUFF_REGISTRY.getKey(this);
    }

    public void apply(ServerPlayer player, double value) {}

    public boolean dependsOnMainHand() { return false; }
}