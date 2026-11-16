package com.shatter.praxis.tier;

import com.shatter.praxis.registry.PraxisDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;
public final class TierMerge {

    private static final long KNOWLEDGE_KEPT_PERCENT = 70;

    public static final int UNCHANGED_COST = 2;

    private TierMerge() {}

    public static void apply(ItemStack left, ItemStack right, ItemStack result) {
        if (left.isEmpty() || right.isEmpty() || result.isEmpty()) return;
        if (!ItemTiers.canHaveTier(left) || !left.is(right.getItem())) return;
        if (!result.is(left.getItem())) return;

        Tier tierLeft = ItemTiers.get(left);
        Tier tierRight = ItemTiers.get(right);
        if (tierLeft == null && tierRight == null) return;

        Tier best = highest(tierLeft, tierRight);

        long knowledgeLeft = tierLeft == null ? 0L : ItemKnowledge.getMilli(left);
        long knowledgeRight = tierRight == null ? 0L : ItemKnowledge.getMilli(right);
        long merged = Math.max(knowledgeLeft, knowledgeRight) * KNOWLEDGE_KEPT_PERCENT / 100;

        if (!ItemTiers.set(result, best)) return;

        if (!best.isMax() && merged > 0) {
            result.set(PraxisDataComponents.KNOWLEDGE.get(), merged);
        }
    }

    public static ItemStack createUnchanged(ItemStack left, ItemStack right) {
        if (left.isEmpty() || right.isEmpty()) return ItemStack.EMPTY;
        if (!ItemTiers.canHaveTier(left) || !left.is(right.getItem())) return ItemStack.EMPTY;
        if (left.getDamageValue() != 0 || right.getDamageValue() != 0) return ItemStack.EMPTY;
        if (!Objects.equals(left.get(DataComponents.ENCHANTMENTS), right.get(DataComponents.ENCHANTMENTS))) {
            return ItemStack.EMPTY;
        }
        if (ItemTiers.get(left) == null && ItemTiers.get(right) == null) return ItemStack.EMPTY;

        ItemStack result = left.copy();
        apply(left, right, result);

        if (ItemStack.isSameItemSameComponents(result, left)
            && ItemStack.isSameItemSameComponents(result, right)) {
            return ItemStack.EMPTY;
        }
        return result;
    }

    private static Tier highest(Tier a, Tier b) {
        if (a == null) return b;
        if (b == null) return a;
        return a.level() >= b.level() ? a : b;
    }
}