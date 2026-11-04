package com.shatter.praxis.buff;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class AttributeBuff extends Buff {

    private final Holder<Attribute> attribute;
    private final AttributeModifier.Operation operation;
    private final double factor;

    /**
    *   @param attribute atributo que se modifica
    *   @param operation cómo se aplica (por ejemplo, un porcentaje sobre el valor base)
    *   @param factor    conversión del valor del JSON al valor del modificador (1.0 = sin conversión)
    */
    public AttributeBuff(Holder<Attribute> attribute, AttributeModifier.Operation operation, double factor) {
        this.attribute = attribute;
        this.operation = operation;
        this.factor = factor;
    }

    @Override
    public void apply(ServerPlayer player, double value) {
        AttributeInstance instance = player.getAttribute(attribute);
        ResourceLocation id = getId();
        if (instance == null || id == null) return;

        if (value <= 0.0) {
            instance.removeModifier(id);
        } else {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, value * factor, operation));
        }
    }
}