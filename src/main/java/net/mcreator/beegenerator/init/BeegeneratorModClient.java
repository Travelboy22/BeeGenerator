package net.mcreator.beegenerator.init;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import net.minecraft.client.gui.screens.MenuScreens;

import net.mcreator.beegenerator.client.gui.PowerbeemenuScreen;
import net.mcreator.beegenerator.client.particle.YellowZapParticle;
import net.mcreator.beegenerator.BeegeneratorMod;

/** Client only: registers the generator screen and the yellow_zap particle renderer on the mod bus. */
@Mod.EventBusSubscriber(modid = BeegeneratorMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class BeegeneratorModClient {
	@SubscribeEvent
	public static void clientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> MenuScreens.register(BeegeneratorModMenus.POWERBEEMENU.get(), PowerbeemenuScreen::new));
	}

	@SubscribeEvent
	public static void registerParticles(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(BeegeneratorModParticleTypes.YELLOW_ZAP.get(), YellowZapParticle::provider);
	}
}
