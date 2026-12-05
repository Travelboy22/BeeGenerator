package net.mcreator.beegenerator.init;

import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.inventory.MenuType;

import net.mcreator.beegenerator.world.inventory.PowerbeemenuMenu;
import net.mcreator.beegenerator.BeegeneratorMod;

/** Menu types. The generator menu reads the block position from the extra data sent when it opens. */
public class BeegeneratorModMenus {
	public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.MENU_TYPES, BeegeneratorMod.MODID);
	public static final RegistryObject<MenuType<PowerbeemenuMenu>> POWERBEEMENU = REGISTRY.register("powerbeemenu", () -> IForgeMenuType.create(PowerbeemenuMenu::new));
}
