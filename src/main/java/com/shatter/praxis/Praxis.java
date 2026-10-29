package com.shatter.praxis;

import com.shatter.praxis.registry.PraxisAttachments;
import com.shatter.praxis.registry.PraxisRegistries;
import com.shatter.praxis.registry.PraxisSkills;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.NewRegistryEvent;

@Mod(Praxis.MOD_ID)
public class Praxis {

    public static final String MOD_ID = "praxis";

    public Praxis(IEventBus modEventBus) {
        modEventBus.addListener(this::onNewRegistry);
        PraxisSkills.SKILLS.register(modEventBus);
        PraxisAttachments.ATTACHMENTS.register(modEventBus);

        //LOG
        modEventBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) ->
            e.enqueueWork(() -> {
                System.out.println("Praxis: " + PraxisRegistries.SKILL_REGISTRY.size() + " skills registradas");
                PraxisRegistries.SKILL_REGISTRY.keySet()
                        .forEach(id -> System.out.println(" - " + id));
            }));
    }

    private void onNewRegistry(NewRegistryEvent event) {
        event.register(PraxisRegistries.SKILL_REGISTRY);
    }
}
