package com.shatter.praxis.skill;

public final class KnowledgeXp {

    // Procentaje que se obtiene de la skill.
    public static final int KNOWLEDGE_PERCENT = 20;

    // Probabilidad de recibir Knowledge cuando la skill NO esta al maximo.
    // Con la skill al maximo 100% de probabilidad.
    public static final float CHANCE_BELOW_MAX = 0.10f;

    private KnowledgeXp() {}

    public static long milliFor(long xp) {
        return xp * PlayerKnowledge.UNITS_PER_KNOWLEDGE * KNOWLEDGE_PERCENT / 100;
    }
}