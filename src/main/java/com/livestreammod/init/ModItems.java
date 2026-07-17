package com.livestreammod.init;

import com.livestreammod.LivestreamModMod;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

public class ModItems {
	public static final ResourceKey<Item> BROWN_LEAVES_KEY = key("brown_leaves");
	public static final Item BROWN_LEAVES = register(BROWN_LEAVES_KEY,
			new BlockItem(ModBlocks.BROWN_LEAVES, new Item.Properties().setId(BROWN_LEAVES_KEY)));

	private static ResourceKey<Item> key(String path) {
		return ResourceKey.create(Registries.ITEM, LivestreamModMod.id(path));
	}

	private static Item register(ResourceKey<Item> key, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	// Call register() from LivestreamModMod.onInitialize()
	public static void register() {
		ResourceKey<CreativeModeTab> naturalBlocks = ResourceKey.create(
				Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("minecraft", "natural_blocks"));
		CreativeModeTabEvents.modifyOutputEvent(naturalBlocks).register(entries -> entries.accept(BROWN_LEAVES));
	}
}
