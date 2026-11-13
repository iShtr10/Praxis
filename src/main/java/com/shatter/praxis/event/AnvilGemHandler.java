package com.shatter.praxis.event;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.item.TierGemItem;
import com.shatter.praxis.tier.ItemKnowledge;
import com.shatter.praxis.tier.ItemTiers;
import com.shatter.praxis.tier.Tier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

@EventBusSubscriber(modid = Praxis.MOD_ID)
public class AnvilGemHandler {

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

        int cost = AnvilUpgradeSupport.tierCost(access, gemTier);
        cost += AnvilUpgradeSupport.applyRename(event, left, output);

        AnvilUpgradeSupport.finish(event, output, cost);
    }
}