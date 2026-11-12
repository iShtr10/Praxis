package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.item.TierGemItem;
import com.shatter.praxis.tier.ItemKnowledge;
import com.shatter.praxis.tier.ItemTiers;
import com.shatter.praxis.tier.Tier;
import com.shatter.praxis.tier.TierDefinition;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class AnvilGemHandler {

    private static final double DEFAULT_COST_PER_TIER = 1.5;
    private static final int RENAME_EXTRA_COST = 1;
    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();

        if (!(right.getItem() instanceof TierGemItem gem)) return;
        if (!ItemTiers.canHaveTier(left)) return;

        RegistryAccess access = event.getPlayer().level().registryAccess();
        Tier gemTier = gem.getTier();
        Tier current = ItemTiers.get(left);

        int currentLevel = current == null ? 0 : current.level();
        if (gemTier.level() != currentLevel + 1) return;

        if (current != null && !ItemKnowledge.isReady(access, left)) return;

        ItemStack output = left.copy();
        ItemTiers.set(output, gemTier);

        int cost = upgradeCost(access, gemTier);

        String name = event.getName();
        if (name != null) {
            if (!name.isBlank()) {
                if (!name.equals(left.getHoverName().getString())) {
                    output.set(DataComponents.CUSTOM_NAME, Component.literal(name));
                    cost += RENAME_EXTRA_COST;
                }
            } else if (left.has(DataComponents.CUSTOM_NAME)) {
                output.remove(DataComponents.CUSTOM_NAME);
                cost += RENAME_EXTRA_COST;
            }
        }

        event.setOutput(output);
        event.setCost(cost);
        event.setMaterialCost(1);
    }

    private static int upgradeCost(RegistryAccess access, Tier target) {
        TierDefinition definition = TierDefinition.get(access, target);
        if (definition != null && definition.upgradeCost().isPresent()) {
            return definition.upgradeCost().get();
        }
        return (int) Math.ceil(DEFAULT_COST_PER_TIER * target.level());
    }
}