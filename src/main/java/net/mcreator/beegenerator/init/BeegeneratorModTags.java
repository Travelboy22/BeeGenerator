package net.mcreator.beegenerator.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.mcreator.beegenerator.BeegeneratorMod;

/**
 * The tags that make the generator data-driven. Their default contents are in data/beegenerator/tags; a datapack or
 * KubeJS can add to or replace them.
 */
public final class BeegeneratorModTags {
	/** Entity types that always count as bees (vanilla bee by default). */
	public static final TagKey<EntityType<?>> POWER_BEES = TagKey.create(Registries.ENTITY_TYPE, id("power_bees"));
	/** Entity types that never count, even if their id matches the name fallback. Empty by default. */
	public static final TagKey<EntityType<?>> NOT_POWER_BEES = TagKey.create(Registries.ENTITY_TYPE, id("not_power_bees"));
	/** Blocks that work as the post on top of the generator (all fences by default). */
	public static final TagKey<Block> BEE_POSTS = TagKey.create(Registries.BLOCK, id("bee_posts"));
	/** Items accepted in the left slot; each one raises output (Pollen Processor by default). */
	public static final TagKey<Item> GENERATION_UPGRADES = TagKey.create(Registries.ITEM, id("generation_upgrades"));
	/** Items accepted in the right slot; each one adds storage (Nectar Capacitor by default). */
	public static final TagKey<Item> CAPACITY_UPGRADES = TagKey.create(Registries.ITEM, id("capacity_upgrades"));

	private BeegeneratorModTags() {
	}

	private static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(BeegeneratorMod.MODID, path);
	}
}
