package com.example.headmobs.client;

import com.example.headmobs.HeadMobsMod;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;

/** Modelo GeckoLib generico: aponta para geo/, animations/ e textures/entity/ com o mesmo nome. */
public class HeadMobModel<T extends GeoAnimatable> extends GeoModel<T> {
    private final ResourceLocation model;
    private final ResourceLocation texture;
    private final ResourceLocation animation;

    public HeadMobModel(String name) {
        this.model = new ResourceLocation(HeadMobsMod.MOD_ID, "geo/" + name + ".geo.json");
        this.texture = new ResourceLocation(HeadMobsMod.MOD_ID, "textures/entity/" + name + ".png");
        this.animation = new ResourceLocation(HeadMobsMod.MOD_ID, "animations/" + name + ".animation.json");
    }

    @Override
    public ResourceLocation getModelResource(T animatable) {
        return model;
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return texture;
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return animation;
    }
}
