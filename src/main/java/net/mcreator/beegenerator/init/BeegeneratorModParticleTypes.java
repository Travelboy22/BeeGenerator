/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.beegenerator.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.ParticleType;

import net.mcreator.beegenerator.BeegeneratorMod;

public class BeegeneratorModParticleTypes {
	public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(Registries.PARTICLE_TYPE, BeegeneratorMod.MODID);
	public static final DeferredHolder<ParticleType<?>, SimpleParticleType> YELLOW_ZAP = REGISTRY.register("yellow_zap", () -> new SimpleParticleType(false));
}