package com.example.headmobs.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class HeadMobRenderer<T extends Mob & GeoEntity> extends GeoEntityRenderer<T> {
    public HeadMobRenderer(EntityRendererProvider.Context context, String modelName, float shadowRadius, float scale) {
        super(context, new HeadMobModel<>(modelName));
        this.shadowRadius = shadowRadius * scale;
        this.withScale(scale);
    }
}
