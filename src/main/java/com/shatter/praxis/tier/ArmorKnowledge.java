package com.shatter.praxis.tier;

import com.shatter.praxis.advancement.PraxisAdvancements;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public final class ArmorKnowledge {

    private ArmorKnowledge() {}

    public static void award(ServerPlayer player ,long milli) {
        if (milli <= 0 || player.isCreative()) {
            return;
        }

        RegistryAccess access = player.level().registryAccess();

        List<ItemStack> elegible = new ArrayList<>(4);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) {
                continue;
            }
            ItemStack piece = player.getItemBySlot(slot);
            if (piece.is(Items.ELYTRA)) {
                continue;
            }
            if (ItemKnowledge.canGain(access, piece)) {
                elegible.add(piece);
            }
        }

        if (elegible.isEmpty()) {
            return;
        }

        for (ItemStack piece : elegible) {
            ItemKnowledge.addMilli(access, piece, milli);
            PraxisAdvancements.checkItemKnowledge(player, piece);
        }
    }
}