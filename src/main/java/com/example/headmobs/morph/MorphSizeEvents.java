package com.example.headmobs.morph;

import com.example.headmobs.HeadMobsMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.UUID;

/** Faz a hitbox do jogador transformado ser a do mob (roda no cliente e no servidor). */
@Mod.EventBusSubscriber(modid = HeadMobsMod.MOD_ID)
public final class MorphSizeEvents {
    private MorphSizeEvents() {}

    @SubscribeEvent
    public static void onSize(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Player player)) return;

        Map<UUID, String> morphs = player.level().isClientSide ? MorphState.CLIENT : MorphState.SERVER;
        String id = morphs.get(player.getUUID());
        if (id == null) return;

        EntityType<? extends Mob> type = MorphRegistry.get(id);
        if (type == null) return;

        // mesma hitbox em todas as poses; altura dos olhos = 85% da altura, como nos mobs
        event.setNewSize(type.getDimensions(), true);
    }
}
