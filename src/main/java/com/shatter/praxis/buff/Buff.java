package com.shatter.praxis.buff;

import com.shatter.praxis.registry.PraxisRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public abstract class Buff {

    // ID registrado de este buffo, por ejemplo praxis:mining_speed
    public ResourceLocation getId() {
        return PraxisRegistries.BUFF_REGISTRY.getKey(this);
    }

    /*
    * Se llama cuando cambia el valor del buffo para el jugador (al entrar, reaparecer o subir de nivel).
    * Value es 0 si el jugador no tiene el buffo. Los buffos de atributos lo usan para poner o quitar
    * su modificador; los que se resuelven en eventos no necesitan hacer nada acá.
    */
    public void apply(ServerPlayer player, double value) {}

    public boolean dependsOnMainHand() { return false; }
}