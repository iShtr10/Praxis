package com.shatter.praxis.skill;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public final class FishingXp {

    private static final long CATCH_XP = 20;

    private static final long ENCHANTED_BOOK_XP = 100;

    private FishingXp() {}

    public static long xpFor(List<ItemStack> drops) {
        for (ItemStack drop : drops) {
            if (drop.is(Items.ENCHANTED_BOOK)) {
                return ENCHANTED_BOOK_XP;
            }
        }
        return  CATCH_XP;
    }
}