package com.livestreammod.init;

import com.livestreammod.LivestreamModMod;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class ModBlocks {
	public static final ResourceKey<Block> BROWN_LEAVES_KEY = key("brown_leaves");
	public static final Block BROWN_LEAVES = register(BROWN_LEAVES_KEY, new UntintedParticleLeavesBlock(
			0.1f, ParticleTypes.PALE_OAK_LEAVES,
			BlockBehaviour.Properties.of()
					.setId(BROWN_LEAVES_KEY)
					.mapColor(MapColor.PLANT)
					.strength(0.2f)
					.randomTicks()
					.sound(SoundType.GRASS)
					.noOcclusion()
					.ignitedByLava()
	));

	private static ResourceKey<Block> key(String path) {
		return ResourceKey.create(Registries.BLOCK, LivestreamModMod.id(path));
	}

	private static Block register(ResourceKey<Block> key, Block block) {
		return Registry.register(BuiltInRegistries.BLOCK, key, block);
	}

	// Call register() from LivestreamModMod.onInitialize()
	public static void register() {
	}
}
