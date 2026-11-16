package com.shatter.praxis;

import com.shatter.praxis.registry.*;
import com.shatter.praxis.skill.SkillDefinition;
import com.shatter.praxis.network.PraxisNetwork;
import com.shatter.praxis.tier.TierDefinition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

@Mod(Praxis.MOD_ID)
public class Praxis {

    public static final String MOD_ID = "praxis";

    public Praxis(IEventBus modEventBus) {
        modEventBus.addListener(this::onNewRegistry);
        modEventBus.addListener(this::onNewDatapackRegistry);
        modEventBus.addListener(PraxisNetwork::register);
        PraxisSkills.SKILLS.register(modEventBus);
        PraxisAttachments.ATTACHMENTS.register(modEventBus);
        PraxisBuffs.BUFFS.register(modEventBus);
        PraxisDataComponents.DATA_COMPONENTS.register(modEventBus);
        PraxisItems.ITEMS.register(modEventBus);
        PraxisCreativeTabs.TABS.register(modEventBus);
        PraxisLootConditions.LOOT_CONDITIONS.register(modEventBus);
        PraxisLootModifiers.LOOT_MODIFIERS.register(modEventBus);
    }

    private void onNewRegistry(NewRegistryEvent event) {
        event.register(PraxisRegistries.SKILL_REGISTRY);
        event.register(PraxisRegistries.BUFF_REGISTRY);
    }

    private void onNewDatapackRegistry(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(
                PraxisRegistries.SKILL_DEFINITION_KEY,
                SkillDefinition.CODEC,
                SkillDefinition.CODEC);

        event.dataPackRegistry(
                PraxisRegistries.TIER_DEFINITION_KEY,
                TierDefinition.CODEC,
                TierDefinition.CODEC);
    }
}
