package com.shatter.praxis.tier;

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

        long share = milli / elegible.size();
        long remainder = milli % elegible.size();
        for (int i = 0; i < elegible.size(); i++) {
            ItemKnowledge.addMilli(access, elegible.get(i), share + (i < remainder ? 1 : 0));
        }
    }
}