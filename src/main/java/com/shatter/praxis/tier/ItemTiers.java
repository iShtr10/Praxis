package com.shatter.praxis.tier;

import com.shatter.praxis.registry.PraxisDataComponents;
import com.shatter.praxis.registry.PraxisTags;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class ItemTiers {

    private ItemTiers() {}

    public static boolean canHaveTier(ItemStack stack) {
        return !stack.isEmpty() && stack.is(PraxisTags.TIERABLE);
    }

    @Nullable
    public static Tier get(ItemStack stack) {
        return stack.get(PraxisDataComponents.TIER.get());
    }

    public static boolean set(ItemStack stack, @Nullable Tier tier) {
        if (!canHaveTier(stack)) {
            return false;
        }
        stack.remove(PraxisDataComponents.KNOWLEDGE.get());
        if (tier == null) {
            stack.remove(PraxisDataComponents.TIER.get());
        } else {
            stack.set(PraxisDataComponents.TIER.get(), tier);
        }
        return true;
    }
}