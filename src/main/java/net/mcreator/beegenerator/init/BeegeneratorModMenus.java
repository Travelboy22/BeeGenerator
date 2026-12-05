package net.mcreator.beegenerator.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;

import net.minecraft.world.inventory.MenuType;
import net.minecraft.core.registries.Registries;

import net.mcreator.beegenerator.world.inventory.PowerbeemenuMenu;
import net.mcreator.beegenerator.BeegeneratorMod;

/** Menu types. The generator menu reads the block position from the extra data sent when it opens. */
public class BeegeneratorModMenus {
	public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(Registries.MENU, BeegeneratorMod.MODID);
	public static final DeferredHolder<MenuType<?>, MenuType<PowerbeemenuMenu>> POWERBEEMENU = REGISTRY.register("powerbeemenu", () -> IMenuTypeExtension.create(PowerbeemenuMenu::new));
}
