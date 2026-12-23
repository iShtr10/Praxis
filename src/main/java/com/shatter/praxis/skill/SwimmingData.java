package com.shatter.praxis.skill;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
public class SwimmingData {

    private static final long NOT_SET = -1L;

    public static final Codec<SwimmingData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.LONG.fieldOf("last_total_cm").forGetter(data -> data.lastTotalCm),
                    Codec.LONG.fieldOf("pending_cm").forGetter(data -> data.pendingCm)
            ).apply(instance, SwimmingData::new));

    private long lastTotalCm;
    private long pendingCm;

    public SwimmingData() {
        this(NOT_SET, 0L);
    }

    public SwimmingData(long lastTotalCm, long pendingCm) {
        this.lastTotalCm = lastTotalCm;
        this.pendingCm = pendingCm;
    }

    public boolean hasLastTotal() {
        return lastTotalCm != NOT_SET;
    }

    public long getLastTotalCm() {
        return lastTotalCm;
    }

    public void setLastTotalCm(long value) {
        this.lastTotalCm = value;
    }

    public long getPendingCm() {
        return pendingCm;
    }

    public void setPendingCm(long value) {
        this.pendingCm = value;
    }
}