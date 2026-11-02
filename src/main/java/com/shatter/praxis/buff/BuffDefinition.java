package com.shatter.praxis.buff;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Optional;

/*
* Un buffo dentro del JSON de una skill: que buffo es y cuanto vale en cada nivel.
*
* Reglas para el valor de un nivel:
*   1. Dentro de la lista, se usa el valor de esa posicion.
*   2. Pasado el final de la lista: ultimo valor + (niveles extra x extra_per_level).
*       Sin extra_per_level, se queda en el ultimo.
*   3. Si hay cap, el valor nunca lo supera
*/
public record BuffDefinition(ResourceLocation buff, List<Double> values, Optional<Double> extraPerLevel, Optional<Double> cap) {

    public static final Codec<BuffDefinition> CODEC = RecordCodecBuilder.create( instance ->
            instance.group(
                    ResourceLocation.CODEC.fieldOf("buff").forGetter(BuffDefinition::buff),
                    Codec.DOUBLE.listOf().fieldOf("values").forGetter(BuffDefinition::values),
                    Codec.DOUBLE.optionalFieldOf("extra_per_level").forGetter(BuffDefinition::extraPerLevel),
                    Codec.DOUBLE.optionalFieldOf("cap").forGetter(BuffDefinition::cap)
            ).apply(instance, BuffDefinition::new));

    // Valor del buffo ne el nivel dado. El nivel 0 no tiene buffo.
    public double valueAt(int level) {
        if(level <= 0 || values.isEmpty()) return 0.0;

        double value;
        if (level <= values.size()) {
            value = values.get(level - 1);
        } else {
            double last = values.get(values.size() - 1);
            value = last + (level - values.size()) * extraPerLevel.orElse(0.0);
        }

        return Math.min(value, cap.orElse(Double.MAX_VALUE));
    }
}