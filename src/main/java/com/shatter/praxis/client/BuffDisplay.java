package com.shatter.praxis.client;

import com.shatter.praxis.registry.PraxisBuffs;
import net.minecraft.resources.Identifier;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

public final class BuffDisplay {

    private record Format(double factor, boolean percent) {}

    private static final Format PERCENT = new Format(100.0, true);

    private static final Map<Identifier, Format> FORMATS = Map.of(
            PraxisBuffs.COMBAT_DAMAGE.getId(), new Format(1.0, false),
            PraxisBuffs.ARROW_DAMAGE.getId(), new Format(1.0, false),
            PraxisBuffs.DAMAGE_RESISTANCE.getId(), new Format(PraxisBuffs.ARMOR_POINTS_PER_UNIT, false),
            PraxisBuffs.EXTRA_HEALTH.getId(), new Format(0.5, false),
            PraxisBuffs.EXTRA_ENCHANTMENTS.getId(), new Format(1.0, false)
    );

    private BuffDisplay() {}

    public static String format(Identifier buff, double value) {
        Format format = FORMATS.getOrDefault(buff, PERCENT);
        String number = BigDecimal.valueOf(value * format.factor())
                .setScale(2, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString();

        return "+" + number + (format.percent() ? "%" : "");
    }
}