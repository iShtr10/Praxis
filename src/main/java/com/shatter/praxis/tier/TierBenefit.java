package com.shatter.praxis.tier;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public enum TierBenefit {
    DURABILITY(true, false),
    EFFICIENCY(true, false),
    DAMAGE(false, false),
    ATTACK_SPEED(true, false),
    REACH(false, false),
    RIPTIDE_BOOST(true, false),
    ARROW_SPEED(true, false),
    CHARGE_TIME_REDUCTION(true, true),
    RELOAD_TIME_REDUCTION(true, true),
    CATCH_TIME_REDUCTION(true, true),
    PROTECTION(false, false),
    SHIELD_COOLDOWN_REDUCTION(true, true);

    private final boolean percent;
    private final boolean reduction;

    TierBenefit(boolean percent, boolean reduction) {
        this.percent = percent;
        this.reduction = reduction;
    }

    public String langKey() {
        return "tooltip.praxis.benefit." + name().toLowerCase(Locale.ROOT);
    }

    public String format(double value) {
        double shown = percent ? value * 100.0 : value;
        String number = BigDecimal.valueOf(shown)
                .setScale(2, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString();
        return (reduction ? "-" : "+") + number + (percent ? "%" : "");
    }
}