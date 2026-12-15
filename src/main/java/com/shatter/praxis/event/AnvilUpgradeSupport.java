package com.shatter.praxis.event;

import com.shatter.praxis.tier.Tier;
import com.shatter.praxis.tier.TierDefinition;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

public final class AnvilUpgradeSupport {

    public static final int MAX_ANVIL_COST = 39;

    private static final double DEFAULT_COST_PER_TIER = 1.5;
    private static final int RENAME_EXTRA_COST = 1;

    private AnvilUpgradeSupport() {}

    public static int tierCost(RegistryAccess access, Tier tier) {
        TierDefinition definition = TierDefinition.get(access, tier);
        if (definition != null && definition.upgradeCost().isPresent()) {
            return definition.upgradeCost().get();
        }
        return (int) Math.ceil(DEFAULT_COST_PER_TIER * tier.level());
    }

    public static int applyRename(AnvilUpdateEvent event, ItemStack left, ItemStack output) {
        String name = event.getName();
        if (name == null) {
            return 0;
        }
        if (!name.isBlank()) {
            if (!name.equals(left.getHoverName().getString())) {
                output.set(DataComponents.CUSTOM_NAME, Component.literal(name));
                return RENAME_EXTRA_COST;
            }
        } else if (left.has(DataComponents.CUSTOM_NAME)) {
            output.remove(DataComponents.CUSTOM_NAME);
            return RENAME_EXTRA_COST;
        }
        return 0;
    }

    public static void finish(AnvilUpdateEvent event, ItemStack output,  int cost) {
        event.setOutput(output);
        event.setXpCost(Math.min(cost, MAX_ANVIL_COST));
        event.setMaterialCost(1);
    }
}