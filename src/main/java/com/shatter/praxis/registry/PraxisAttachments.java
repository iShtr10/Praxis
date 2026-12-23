package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.skill.*;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import com.mojang.serialization.MapCodec;

import java.util.function.Supplier;

public class PraxisAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Praxis.MOD_ID);

    public static final Supplier<AttachmentType<PlayerSkills>> PLAYER_SKILLS =
            ATTACHMENTS.register("player_skills", () ->
                    AttachmentType.builder(() -> new PlayerSkills())
                            .serialize(MapCodec.assumeMapUnsafe(PlayerSkills.CODEC))      // se guarda con el jugador
                            .copyOnDeath()                      // sobreescribe a la muerte
                            .sync(PlayerSkills.STREAM_CODEC)    // se envia al cliente
                            .build());

    public static final Supplier<AttachmentType<KillCounters>> KILL_COUNTERS =
            ATTACHMENTS.register("kill_counters", () ->
                    AttachmentType.builder(() -> new KillCounters())
                            .serialize(MapCodec.assumeMapUnsafe(KillCounters.CODEC))      // se guarda con el jugador
                            .copyOnDeath()                      // sobreescribe a la muerte// se envia al cliente
                            .build());

    public static final Supplier<AttachmentType<XpRemainders>> XP_REMAINDERS =
            ATTACHMENTS.register("xp_remainders", () ->
                    AttachmentType.builder(() -> new XpRemainders())
                            .serialize(MapCodec.assumeMapUnsafe(XpRemainders.CODEC))
                            .copyOnDeath()
                            .build());

    public static final Supplier<AttachmentType<ExplorationData>> EXPLORATION_DATA =
            ATTACHMENTS.register("exploration_data", () ->
                    AttachmentType.builder(() -> new ExplorationData())
                            .serialize(MapCodec.assumeMapUnsafe(ExplorationData.CODEC))
                            .copyOnDeath()
                            .build());

    public static final Supplier<AttachmentType<PlayerKnowledge>> PLAYER_KNOWLEDGE =
            ATTACHMENTS.register("player_knowledge", () ->
                    AttachmentType.builder(() -> new PlayerKnowledge())
                            .serialize(PlayerKnowledge.CODEC.fieldOf("milli"))
                            .copyOnDeath()
                            .sync(PlayerKnowledge.STREAM_CODEC)
                            .build());

    public static final Supplier<AttachmentType<SwimmingData>> SWIMMING_DATA =
            ATTACHMENTS.register("swimming_data", () ->
                    AttachmentType.builder(() -> new SwimmingData())
                            .serialize(MapCodec.assumeMapUnsafe(SwimmingData.CODEC))
                            .copyOnDeath()
                            .build());
}