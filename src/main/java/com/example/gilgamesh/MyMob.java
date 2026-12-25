package com.example.gilgamesh;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.world.item.CreativeModeTabs;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

public class MyMob implements ModInitializer {

	public static final String MOD_ID = "gilgamesh";
	public static Item MYMOB_EGG;

	@Override
	public void onInitialize() {
		MyMobEntity.TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("my_mob"),
			EntityType.Builder.of(MyMobEntity::new, MobCategory.CREATURE)
				.sized(0.70F, 1.90F).clientTrackingRange(10).build("my_mob"));
		FabricDefaultAttributeRegistry.register(MyMobEntity.TYPE, MyMobEntity.createAttributes());
		MYMOB_EGG = Registry.register(BuiltInRegistries.ITEM, id("my_mob_spawn_egg"),
			new SpawnEggItem(MyMobEntity.TYPE, 0x7C5CFF, 0x5740B3, new Item.Properties()));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS)
			.register(entries -> entries.accept(MYMOB_EGG));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
