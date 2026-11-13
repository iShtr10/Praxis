package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.tier.Tier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class PraxisCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Praxis.MOD_ID);

    public static final Supplier<CreativeModeTab> PRAXIS = TABS.register("praxis", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.praxis"))
                    .icon(() -> new ItemStack(PraxisItems.tierGem(Tier.V).get()))
                    .displayItems((parameters, output) -> {
                        for (Tier tier : Tier.values()) {
                            output.accept(PraxisItems.tierGem(tier).get());
                        }
                        for (Tier tier : Tier.values()) {
                            output.accept(PraxisItems.tierScroll(tier).get());
                        }
                    })
                    .build());
}