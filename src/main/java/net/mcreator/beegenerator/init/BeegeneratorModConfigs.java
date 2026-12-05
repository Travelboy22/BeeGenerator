package net.mcreator.beegenerator.init;

import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModContainer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.mcreator.beegenerator.configuration.BeegenconfigConfiguration;
import net.mcreator.beegenerator.configuration.BeegenClientConfiguration;

/**
 * Registers the two config files: config/beegenconfig.toml (gameplay, COMMON) and config/beegenerator-client.toml
 * (menu visuals, CLIENT). On the client it also enables NeoForge's built-in config screen in the Mods list.
 */
public class BeegeneratorModConfigs {
	@EventBusSubscriber(modid = "beegenerator")
	public static class CommonRegistry {
		@SubscribeEvent
		public static void register(FMLConstructModEvent event) {
			event.enqueueWork(() -> {
				ModContainer container = ModList.get().getModContainerById("beegenerator").get();
				container.registerConfig(ModConfig.Type.COMMON, BeegenconfigConfiguration.SPEC, "beegenconfig.toml");
				container.registerConfig(ModConfig.Type.CLIENT, BeegenClientConfiguration.SPEC, "beegenerator-client.toml");
			});
		}
	}

	@EventBusSubscriber(modid = "beegenerator", value = Dist.CLIENT)
	public static class ClientRegistry {
		@SubscribeEvent
		public static void register(FMLConstructModEvent event) {
			event.enqueueWork(() -> {
				ModContainer container = ModList.get().getModContainerById("beegenerator").get();
				container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
			});
		}
	}
}
