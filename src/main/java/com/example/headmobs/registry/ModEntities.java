package com.example.headmobs.registry;

import com.example.headmobs.HeadMobsMod;
import com.example.headmobs.entity.CatNapEntity;
import com.example.headmobs.entity.HeadSeaMonsterEntity;
import com.example.headmobs.entity.HouseHeadBabyEntity;
import com.example.headmobs.entity.HouseHeadEntity;
import com.example.headmobs.entity.MegaHornEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES, HeadMobsMod.MOD_ID);

    // Modelo: ~7.6 blocos de largura (pernas), ~11 de altura. Hitbox do corpo: 4 x 11.
    // Todas as entidades tem 30 blocos de altura (hitbox e modelo escalado em ClientEvents).
    public static final RegistryObject<EntityType<HouseHeadEntity>> HOUSE_HEAD = ENTITIES.register("house_head",
            () -> EntityType.Builder.of(HouseHeadEntity::new, MobCategory.MONSTER)
                    .sized(9.7F, 30.0F)
                    .clientTrackingRange(48)
                    .build("house_head"));

    // Modelo: ~1.8 blocos de largura, ~4.1 de altura, ~5 de comprimento (cabeça projetada para frente).
    public static final RegistryObject<EntityType<HeadSeaMonsterEntity>> HEAD_SEA_MONSTER = ENTITIES.register("head_sea_monster",
            () -> EntityType.Builder.of(HeadSeaMonsterEntity::new, MobCategory.MONSTER)
                    .sized(14.6F, 30.0F)
                    .clientTrackingRange(48)
                    .build("head_sea_monster"));

    // Modelo: ~1.2 blocos de largura, ~2.9 de altura (caudas se estendem para trás).
    public static final RegistryObject<EntityType<CatNapEntity>> CAT_NAP = ENTITIES.register("cat_nap",
            () -> EntityType.Builder.of(CatNapEntity::new, MobCategory.MONSTER)
                    .sized(13.9F, 30.0F)
                    .clientTrackingRange(48)
                    .build("cat_nap"));

    // Modelo: ~10.5 blocos de largura, 20 de altura.
    public static final RegistryObject<EntityType<MegaHornEntity>> MEGA_HORN = ENTITIES.register("mega_horn",
            () -> EntityType.Builder.of(MegaHornEntity::new, MobCategory.MONSTER)
                    .sized(9.0F, 30.0F)
                    .clientTrackingRange(48)
                    .build("mega_horn"));

    // Versao bebe do House Head: 1 bloco de altura (modelo sem escala extra).
    public static final RegistryObject<EntityType<HouseHeadBabyEntity>> HOUSE_HEAD_BABY = ENTITIES.register("house_head_baby",
            () -> EntityType.Builder.of(HouseHeadBabyEntity::new, MobCategory.MONSTER)
                    .sized(1.0F, 1.0F)
                    .clientTrackingRange(10)
                    .build("house_head_baby"));
}
