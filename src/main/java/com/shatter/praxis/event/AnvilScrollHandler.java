package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.item.TierScrollItem;
import com.shatter.praxis.tier.ItemTiers;
import com.shatter.praxis.tier.Tier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class AnvilScrollHandler {

    private static final double SCROLL_DISCOUNT = 0.85;

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();

        if (!(right.getItem() instanceof TierScrollItem scroll)) return;
        if (!ItemTiers.canHaveTier(left)) return;

        RegistryAccess access = event.getPlayer().level().registryAccess();
        Tier target = scroll.getTier();
        Tier current = ItemTiers.get(left);
        int currentLevel = current == null ? 0 : current.level();

        if (target.level() <= currentLevel) return;

        ItemStack output = left.copy();
        ItemTiers.set(output, target);

        int cost = scrollCost(access, currentLevel, target);
        cost += AnvilUpgradeSupport.applyRename(event, left, output);
        AnvilUpgradeSupport.finish(event, output, cost);
    }

    private static int scrollCost(RegistryAccess access, int fromLevel, Tier target) {
        int total = 0;
        for (int level = fromLevel + 1; level <= target.level(); level++) {
            total += AnvilUpgradeSupport.tierCost(access, Tier.byLevel(level));
        }
        return Math.max(1, (int) Math.round(total * SCROLL_DISCOUNT));
    }
}