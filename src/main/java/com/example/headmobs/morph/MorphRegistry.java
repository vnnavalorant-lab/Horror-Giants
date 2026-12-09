package com.example.headmobs.morph;

import com.example.headmobs.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Lista dos mobs em que o jogador pode se transformar (id usado no comando /morph). */
public final class MorphRegistry {
    private static final Map<String, Supplier<EntityType<? extends Mob>>> MORPHS = new LinkedHashMap<>();

    static {
        MORPHS.put("house_head", () -> ModEntities.HOUSE_HEAD.get());
        MORPHS.put("house_head_baby", () -> ModEntities.HOUSE_HEAD_BABY.get());
        MORPHS.put("head_sea_monster", () -> ModEntities.HEAD_SEA_MONSTER.get());
        MORPHS.put("cat_nap", () -> ModEntities.CAT_NAP.get());
        MORPHS.put("mega_horn", () -> ModEntities.MEGA_HORN.get());
    }

    private MorphRegistry() {}

    public static boolean exists(String id) {
        return MORPHS.containsKey(id);
    }

    public static EntityType<? extends Mob> get(String id) {
        Supplier<EntityType<? extends Mob>> s = MORPHS.get(id);
        return s == null ? null : s.get();
    }

    public static Collection<String> ids() {
        return MORPHS.keySet();
    }
}
