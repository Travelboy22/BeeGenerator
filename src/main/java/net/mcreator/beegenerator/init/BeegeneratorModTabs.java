/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.beegenerator.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;

import net.mcreator.beegenerator.BeegeneratorMod;

public class BeegeneratorModTabs {
	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BeegeneratorMod.MODID);
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BEEGENERATOR = REGISTRY.register("beegenerator",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.beegenerator.beegenerator")).icon(() -> new ItemStack(BeegeneratorModBlocks.BEEPOWER.get())).displayItems((parameters, tabData) -> {
				tabData.accept(BeegeneratorModBlocks.BEEPOWER.get().asItem());
				tabData.accept(BeegeneratorModItems.POLLEN_PROCESSOR.get());
				tabData.accept(BeegeneratorModItems.NECTAR_CAPACITOR.get());
			}).build());
}