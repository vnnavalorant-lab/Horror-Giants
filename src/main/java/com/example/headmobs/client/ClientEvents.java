package com.example.headmobs.client;

import com.example.headmobs.HeadMobsMod;
import com.example.headmobs.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HeadMobsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {
    // Escala = 30 / altura original do modelo (3.0 a 20 blocos) -> todas as entidades com 30 blocos.
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.HOUSE_HEAD.get(),
                ctx -> new HeadMobRenderer<>(ctx, "house_head", 3.0F, 2.41F));
        event.registerEntityRenderer(ModEntities.HOUSE_HEAD_BABY.get(),
                ctx -> new HeadMobRenderer<>(ctx, "house_head_baby", 0.4F, 1.0F));
        event.registerEntityRenderer(ModEntities.HEAD_SEA_MONSTER.get(),
                ctx -> new HeadMobRenderer<>(ctx, "head_sea_monster", 1.2F, 7.3F));
        event.registerEntityRenderer(ModEntities.CAT_NAP.get(),
                ctx -> new HeadMobRenderer<>(ctx, "cat_nap", 0.8F, 9.9F));
        event.registerEntityRenderer(ModEntities.MEGA_HORN.get(),
                ctx -> new HeadMobRenderer<>(ctx, "mega_horn", 4.0F, 1.5F));
    }
}
