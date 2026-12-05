package net.mcreator.beegenerator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import net.mcreator.beegenerator.configuration.BeegenconfigConfiguration;
import net.mcreator.beegenerator.configuration.BeegenClientConfiguration;
import net.mcreator.beegenerator.init.*;

@Mod(BeegeneratorMod.MODID)
public class BeegeneratorMod {
	public static final Logger LOGGER = LogManager.getLogger(BeegeneratorMod.class);
	public static final String MODID = "beegenerator";

	public BeegeneratorMod() {
		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
		BeegeneratorModBlocks.REGISTRY.register(modEventBus);
		BeegeneratorModBlockEntities.REGISTRY.register(modEventBus);
		BeegeneratorModItems.REGISTRY.register(modEventBus);
		net.mcreator.beegenerator.guide.GuideBookRecipe.register(modEventBus);
		BeegeneratorModTabs.REGISTRY.register(modEventBus);
		BeegeneratorModMenus.REGISTRY.register(modEventBus);
		BeegeneratorModParticleTypes.REGISTRY.register(modEventBus);
		// gameplay settings (same file name as 1.0.1) and client-only menu settings
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, BeegenconfigConfiguration.SPEC, "beegenconfig.toml");
		ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, BeegenClientConfiguration.SPEC, "beegenerator-client.toml");
	}
}
