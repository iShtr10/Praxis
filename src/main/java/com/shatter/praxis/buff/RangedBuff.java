package com.shatter.praxis.buff;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class RangedBuff extends Buff {

    private final TagKey<Item> weapons;

    public RangedBuff(TagKey<Item> weapons) {
        this.weapons = weapons;
    }

    public boolean appliesTo(AbstractArrow arrow) {
        ItemStack weapon = arrow.getWeaponItem();
        return weapon != null && weapon.is(weapons);
    }
}