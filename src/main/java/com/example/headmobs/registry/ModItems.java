package com.example.headmobs.registry;

import com.example.headmobs.HeadMobsMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, HeadMobsMod.MOD_ID);

    public static final RegistryObject<Item> HOUSE_HEAD_SPAWN_EGG = ITEMS.register("house_head_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.HOUSE_HEAD, 0x8B5A2B, 0xB22222, new Item.Properties()));

    public static final RegistryObject<Item> HOUSE_HEAD_BABY_SPAWN_EGG = ITEMS.register("house_head_baby_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.HOUSE_HEAD_BABY, 0xD9A066, 0xF2A6B3, new Item.Properties()));

    public static final RegistryObject<Item> HEAD_SEA_MONSTER_SPAWN_EGG = ITEMS.register("head_sea_monster_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.HEAD_SEA_MONSTER, 0x1E6F7A, 0x9FD8CB, new Item.Properties()));

    public static final RegistryObject<Item> CAT_NAP_SPAWN_EGG = ITEMS.register("cat_nap_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CAT_NAP, 0x6A3FA0, 0xF2C94C, new Item.Properties()));

    public static final RegistryObject<Item> MEGA_HORN_SPAWN_EGG = ITEMS.register("mega_horn_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.MEGA_HORN, 0x3B3B3B, 0xD94F4F, new Item.Properties()));
}
