package com.shatter.praxis.mixin;

import com.shatter.praxis.buff.EnchantingBoost;
import com.shatter.praxis.skill.EnchantmentRequirement;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

@Mixin(EnchantmentMenu.class)
public class EnchantmentMenuMixin implements EnchantmentRequirement {

    @Shadow @Final public int[] costs;
    @Shadow @Final private RandomSource random;

    @Unique
    private int praxis$requiredLevel;

    @Unique
    private Player praxis$player;

    // La mesa no guarda al jugador, lo guardamos al abrirla
    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
            at = @At("RETURN"))
    private void praxis$storePlayer(int containerId, Inventory inventory, ContainerLevelAccess access,
                                    CallbackInfo ci) {
        praxis$player = inventory.player;
    }

    // Se guarda antes de encantar, porque despues la mesa recalcula los costos
    @Inject(method = "clickMenuButton", at = @At("HEAD"))
    private void praxis$storeRequiredLevel(Player player, int buttonId, CallbackInfoReturnable<Boolean> cir) {
        if (buttonId >= 0 && buttonId < costs.length) {
            praxis$requiredLevel = costs[buttonId];
        }
    }

    @Redirect(method = "getEnchantmentList", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;selectEnchantment(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;ILjava/util/stream/Stream;)Ljava/util/List;"))
    private List<EnchantmentInstance> praxis$selectWithBoost(RandomSource source, ItemStack stack, int cost,
                                                             Stream<Holder<Enchantment>> enchantments) {
        if (EnchantingBoost.powerBonus(praxis$player) <= 0.0) {
            return EnchantmentHelper.selectEnchantment(source, stack, cost, enchantments);
        }
        return EnchantingBoost.select(praxis$player, source, stack, cost, enchantments);
    }

    @Inject(method = "getEnchantmentList", at = @At("RETURN"))
    private void praxis$addExtraEnchantments(RegistryAccess access, ItemStack stack, int slot, int cost,
                                             CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        EnchantingBoost.addExtras(praxis$player, access, random, stack, cost, cir.getReturnValue());
    }

    @Override
    public int praxis$getRequiredLevel() {
        return praxis$requiredLevel;
    }
}