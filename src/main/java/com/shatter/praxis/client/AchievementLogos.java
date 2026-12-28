package com.shatter.praxis.client;

import com.shatter.praxis.Praxis;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

public final class AchievementLogos {

    public static int gemTier = 1;
    public static int scrollTier = 1;

    private AchievementLogos() {}

    public static ItemStackTemplate iconFor(Component description) {
        if (!(description.getContents() instanceof TranslatableContents contents)) return null;

        return switch (contents.getKey()) {
            case "advancement.praxis.tiering.description" -> item("tier_gem_" + gemTier);
            case "advancement.praxis.doomscrolling.description" -> item("tier_scroll_" + scrollTier);
            case "advancement.praxis.the_man.description" -> head();
            default -> null;
        };
    }

    private static ItemStackTemplate item(String name) {
        return new ItemStackTemplate(
                BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(Praxis.MOD_ID, name)),
                DataComponentPatch.EMPTY);
    }

    private static ItemStackTemplate head() {
        return new ItemStackTemplate(Items.PLAYER_HEAD, DataComponentPatch.builder()
                .set(DataComponents.PROFILE,
                        ResolvableProfile.createResolved(Minecraft.getInstance().getGameProfile()))
                .build());
    }
}