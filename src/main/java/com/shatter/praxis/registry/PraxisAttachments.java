package com.shatter.praxis.registry;

import com.shatter.praxis.Praxis;
import com.shatter.praxis.skill.ExplorationData;
import com.shatter.praxis.skill.PlayerSkills;
import com.shatter.praxis.skill.KillCounters;
import com.shatter.praxis.skill.XpRemainders;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class PraxisAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Praxis.MOD_ID);

    public static final Supplier<AttachmentType<PlayerSkills>> PLAYER_SKILLS =
            ATTACHMENTS.register("player_skills", () ->
                    AttachmentType.builder(() -> new PlayerSkills())
                            .serialize(PlayerSkills.CODEC)      // se guarda con el jugador
                            .copyOnDeath()                      // sobreescribe a la muerte
                            .sync(PlayerSkills.STREAM_CODEC)    // se envia al cliente
                            .build());

    public static final Supplier<AttachmentType<KillCounters>> KILL_COUNTERS =
            ATTACHMENTS.register("kill_counters", () ->
                    AttachmentType.builder(() -> new KillCounters())
                            .serialize(KillCounters.CODEC)      // se guarda con el jugador
                            .copyOnDeath()                      // sobreescribe a la muerte// se envia al cliente
                            .build());

    public static final Supplier<AttachmentType<XpRemainders>> XP_REMAINDERS =
            ATTACHMENTS.register("xp_remainders", () ->
                    AttachmentType.builder(() -> new XpRemainders())
                            .serialize(XpRemainders.CODEC)
                            .copyOnDeath()
                            .build());

    public static final Supplier<AttachmentType<ExplorationData>> EXPLORATION_DATA =
            ATTACHMENTS.register("exploration_data", () ->
                    AttachmentType.builder(() -> new ExplorationData())
                            .serialize(ExplorationData.CODEC)
                            .copyOnDeath()
                            .build());
}