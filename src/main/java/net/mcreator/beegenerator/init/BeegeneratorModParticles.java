package net.mcreator.beegenerator.init;

import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.mcreator.beegenerator.client.particle.YellowZapParticle;

/** Client only: ties the yellow_zap particle type to its sprite-based renderer. */
@EventBusSubscriber(Dist.CLIENT)
public class BeegeneratorModParticles {
	@SubscribeEvent
	public static void registerParticles(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(BeegeneratorModParticleTypes.YELLOW_ZAP.get(), YellowZapParticle::provider);
	}
}