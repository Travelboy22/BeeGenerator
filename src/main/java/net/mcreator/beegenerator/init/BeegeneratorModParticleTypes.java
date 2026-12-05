package net.mcreator.beegenerator.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;

import net.mcreator.beegenerator.BeegeneratorMod;

/** Particle types: the yellow spark around working bees. */
public class BeegeneratorModParticleTypes {
	public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, BeegeneratorMod.MODID);
	public static final RegistryObject<SimpleParticleType> YELLOW_ZAP = REGISTRY.register("yellow_zap", () -> new SimpleParticleType(false));
}
