package com.livestreammod;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.livestreammod.init.ModBlocks;
import com.livestreammod.init.ModItems;

public class LivestreamModMod implements ModInitializer {
	public static final String MOD_ID = "livestreammod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing LivestreamMod");

		ModBlocks.register();
		ModItems.register();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
