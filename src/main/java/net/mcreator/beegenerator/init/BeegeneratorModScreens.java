package net.mcreator.beegenerator.init;

import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.mcreator.beegenerator.client.gui.PowerbeemenuScreen;

/** Client only: ties the generator menu type to its screen. */
@EventBusSubscriber(modid = "beegenerator", value = Dist.CLIENT)
public class BeegeneratorModScreens {
	@SubscribeEvent
	public static void clientLoad(RegisterMenuScreensEvent event) {
		event.register(BeegeneratorModMenus.POWERBEEMENU.get(), PowerbeemenuScreen::new);
	}
}
