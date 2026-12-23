package com.shatter.praxis.buff;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.registry.PraxisBuffs;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class EnchantingBoost {

    private EnchantingBoost() {}

    public static double powerBonus(Player player) {
        return player == null ? 0.0 : BuffManager.getValue(player, PraxisBuffs.ENCHANTING_POWER.get());
    }

    private static int boostedCost(Player player, int cost) {
        return (int) Math.round(cost * (1.0 + powerBonus(player)));
    }

    public static List<EnchantmentInstance> select(Player player, RandomSource random, ItemStack stack, int cost, Stream<Holder<Enchantment>> source) {
        List<EnchantmentInstance> results = new ArrayList<>();
        Enchantable enchantable = stack.get(DataComponents.ENCHANTABLE);
        if (enchantable == null) return results;

        int power = boostedCost(player, cost)
                + 1 + random.nextInt(enchantable.value() / 4 + 1) + random.nextInt(enchantable.value() / 4 + 1);

        float span = (random.nextFloat() + random.nextFloat() - 1.0F) * 0.15F;
        power = Mth.clamp(Math.round(power + power * span), 1, Integer.MAX_VALUE);

        List<EnchantmentInstance> available = availableFor(power, source.filter(stack::isPrimaryItemFor));
        if (available.isEmpty()) return results;

        WeightedRandom.getRandomItem(random, available, EnchantmentInstance::weight).ifPresent(results::add);

        while (random.nextInt(50) <= power) {
            if (!results.isEmpty()) {
                EnchantmentHelper.filterCompatibleEnchantments(available, results.getLast());
            }
            if (available.isEmpty()) break;

            WeightedRandom.getRandomItem(random, available, EnchantmentInstance::weight).ifPresent(results::add);
            power /= 2;
        }
        return results;
    }

    public static void addExtras(Player player, RegistryAccess access, RandomSource random, ItemStack stack, int cost, List<EnchantmentInstance> results) {
        if (player == null || results.isEmpty()) return;

        int extras = (int) Math.round(BuffManager.getValue(player, PraxisBuffs.EXTRA_ENCHANTMENTS.get()));
        if (extras <= 0) return;

        var registry = access.lookupOrThrow(Registries.ENCHANTMENT);
        Stream<Holder<Enchantment>> pool;

        if (stack.is(Items.BOOK)) {
            pool = registry.listElements()
                    .<Holder<Enchantment>>map(holder -> holder)
                    .filter(holder -> !holder.is(EnchantmentTags.CURSE) && !holder.is(EnchantmentTags.TREASURE));
        } else {
            pool = registry.get(EnchantmentTags.IN_ENCHANTING_TABLE)
                    .map(HolderSet.Named::stream)
                    .orElseGet(Stream::empty)
                    .filter(stack::isPrimaryItemFor);
        }

        List<EnchantmentInstance> candidates = availableFor(boostedCost(player, cost), pool);

        for (int i = 0; i < extras; i++) {
            candidates.removeIf(candidate -> !results.stream()
                    .allMatch(current -> Enchantment.areCompatible(current.enchantment(), candidate.enchantment())));
            if (candidates.isEmpty()) break;

            WeightedRandom.getRandomItem(random, candidates, EnchantmentInstance::weight).ifPresent(results::add);
        }
    }

    private static List<EnchantmentInstance> availableFor(int power, Stream<Holder<Enchantment>> source) {
        List<EnchantmentInstance> results = new ArrayList<>();
        source.forEach(holder -> {
            Enchantment enchantment = holder.value();
            for (int level = enchantment.getMaxLevel(); level >= enchantment.getMinLevel(); level--) {
                if (power >= enchantment.getMinCost(level)) {
                    results.add(new EnchantmentInstance(holder, level));
                    break;
                }
            }
        });
        return results;
    }
}