package com.example.examplemod.ability;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;

/** What every settings file has in common. No numbers here: they stand in BeamSettings, DashSettings and so on. */
public abstract class AbilitySettings {
    private static final List<AbilitySettings> ALL = new ArrayList<>();
    public String name = "";
    int id;

    static <S extends AbilitySettings> S add(String name, S s) {
        for (AbilitySettings other : ALL) if (other.name.equals(name)) throw new IllegalArgumentException("two abilities are called " + name);
        s.name = name;
        ALL.add(s);
        return s;
    }

    /** After all of them are there. By name, so that server and client agree whichever class was loaded first. */
    static void order() {
        ALL.sort(Comparator.comparing(s -> s.name));
        for (int i = 0; i < ALL.size(); i++) ALL.get(i).id = i;
    }

    public static List<AbilitySettings> all() {
        return ALL;
    }

    static AbilitySettings byId(int id) {
        return id >= 0 && id < ALL.size() ? ALL.get(id) : null;
    }

    /** Server: a new cast of it. */
    abstract AbilityCast<?> cast(LivingEntity caster);

    abstract int cooldown();

    /** Seconds of fire for each target. */
    int fire() {
        return 0;
    }

    /** "minecraft:poison 5 1": id, seconds, level. */
    String[] effects() {
        return new String[0];
    }
}
