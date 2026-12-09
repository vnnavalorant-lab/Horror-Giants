package com.example.headmobs;

import com.example.headmobs.entity.CatNapEntity;
import com.example.headmobs.entity.HeadSeaMonsterEntity;
import com.example.headmobs.entity.HouseHeadBabyEntity;
import com.example.headmobs.entity.HouseHeadEntity;
import com.example.headmobs.entity.MegaHornEntity;
import com.example.headmobs.registry.ModEntities;
import com.example.headmobs.morph.ModNetwork;
import com.example.headmobs.registry.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(HeadMobsMod.MOD_ID)
public class HeadMobsMod {
    public static final String MOD_ID = "headmobs";

    public HeadMobsMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModEntities.ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModNetwork.register();

        modBus.addListener(this::registerAttributes);
        modBus.addListener(this::addCreativeTabItems);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.HOUSE_HEAD.get(), HouseHeadEntity.createAttributes().build());
        event.put(ModEntities.HOUSE_HEAD_BABY.get(), HouseHeadBabyEntity.createAttributes().build());
        event.put(ModEntities.HEAD_SEA_MONSTER.get(), HeadSeaMonsterEntity.createAttributes().build());
        event.put(ModEntities.CAT_NAP.get(), CatNapEntity.createAttributes().build());
        event.put(ModEntities.MEGA_HORN.get(), MegaHornEntity.createAttributes().build());
    }

    private void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.HOUSE_HEAD_SPAWN_EGG);
            event.accept(ModItems.HOUSE_HEAD_BABY_SPAWN_EGG);
            event.accept(ModItems.HEAD_SEA_MONSTER_SPAWN_EGG);
            event.accept(ModItems.CAT_NAP_SPAWN_EGG);
            event.accept(ModItems.MEGA_HORN_SPAWN_EGG);
        }
    }
}
