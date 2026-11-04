package com.shatter.praxis.buff;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;

public class HeldItemAttributeBuff extends Buff {

    private final Holder<Attribute> attribute;
    private final AttributeModifier.Operation operation;
    private final double factor;
    private final TagKey<Item> heldItems;

    public HeldItemAttributeBuff(Holder<Attribute> attribute, AttributeModifier.Operation operation, double factor, TagKey<Item> heldItems) {

        this.attribute = attribute;
        this.operation = operation;
        this.factor = factor;
        this.heldItems = heldItems;
    }

    @Override
    public boolean dependsOnMainHand() { return true; }

    @Override
    public void apply(ServerPlayer player, double value) {

        AttributeInstance instance = player.getAttribute(attribute);
        ResourceLocation id = getId();
        if (instance == null || id == null) return;

        if (value <= 0.0 || !player.getMainHandItem().is(heldItems)) {
            instance.removeModifier(id);
        } else {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, value * factor, operation));
        }
    }
}