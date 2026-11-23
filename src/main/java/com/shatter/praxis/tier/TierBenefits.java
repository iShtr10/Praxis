package com.shatter.praxis.tier;

import net.minecraft.world.item.ItemStack;

import javax.xml.crypto.dom.DOMCryptoContext;
import java.util.EnumMap;
import java.util.Map;
import java.util.zip.DeflaterOutputStream;

import static com.shatter.praxis.tier.ItemCategory.*;
import static com.shatter.praxis.tier.TierBenefit.*;

public final class TierBenefits {


    private static final double[] SCALE = {0.10, 0.20, 0.30, 0.40, 0.60, 0.80, 1.00};


    private static final Map<ItemCategory, Map<TierBenefit, Double>> MAX = new EnumMap<>(ItemCategory.class);


    static {
        put(PICKAXE, DURABILITY, 0.50);
        put(PICKAXE, EFFICIENCY, 0.35);

        put(AXE, DURABILITY, 0.50);
        put(AXE, EFFICIENCY, 0.35);
        put(AXE, ATTACK_SPEED, 0.25);
        put(AXE, DAMAGE, 3.0);

        put(SHOVEL, DURABILITY, 0.50);
        put(SHOVEL, EFFICIENCY, 0.35);

        put(HOE, DURABILITY, 0.50);

        put(SWORD, DURABILITY, 0.50);
        put(SWORD, ATTACK_SPEED, 0.18);
        put(SWORD, REACH, 1.5);
        put(SWORD, DAMAGE, 3.0);

        put(MACE, ATTACK_SPEED, 0.30);
        put(MACE, DAMAGE, 3.0);

        put(TRIDENT, DURABILITY, 0.50);
        put(TRIDENT, DAMAGE, 3.0);
        put(TRIDENT, RIPTIDE_BOOST, 0.50);

        put(BOW, DURABILITY, 0.50);
        put(BOW, ARROW_SPEED, 0.25);
        put(BOW, CHARGE_TIME_REDUCTION, 0.25);

        put(CROSSBOW, DURABILITY, 0.50);
        put(CROSSBOW, RELOAD_TIME_REDUCTION, 0.25);

        put(FISHING_ROD, DURABILITY, 0.50);
        put(FISHING_ROD, CATCH_TIME_REDUCTION, 0.30);

        put(ARMOR, DURABILITY, 0.50);
        put(ARMOR, PROTECTION, 1.5);

        put(SHIELD, DURABILITY, 0.50);
        put(SHIELD, SHIELD_COOLDOWN_REDUCTION, 0.50);

        put(ELYTRA, DURABILITY, 1.00);
    }


    private TierBenefits() {}


    private static void put(ItemCategory category, TierBenefit benefit, double max) {
        MAX.computeIfAbsent(category, key -> new EnumMap<>(TierBenefit.class)).put(benefit, max);
    }


    public static double scale(Tier tier) {
        return SCALE[tier.level() - 1];
    }


    public static boolean has(ItemCategory category, TierBenefit benefit) {
        return max(category, benefit) > 0.0;
    }


    public static double max(ItemCategory category, TierBenefit benefit) {
        Map<TierBenefit, Double> benefits = MAX.get(category);
        return benefits == null ? 0.0 : benefits.getOrDefault(benefit, 0.0);
    }


    public static double value(ItemCategory category, TierBenefit benefit, Tier tier) {
        return max(category, benefit) * scale(tier);
    }


    public static double value(ItemStack stack, TierBenefit benefit) {
        Tier tier = ItemTiers.get(stack);
        if (tier == null) return 0.0;

        ItemCategory category = ItemCategory.of(stack);
        if (category == null) return 0.0;

        return value(category, benefit, tier);
    }
}