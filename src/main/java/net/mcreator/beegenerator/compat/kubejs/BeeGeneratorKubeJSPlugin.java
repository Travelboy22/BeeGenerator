package net.mcreator.beegenerator.compat.kubejs;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;

import net.mcreator.beegenerator.api.BeeGeneratorApi;
import net.mcreator.beegenerator.api.BeeGeneratorHooks;

/**
 * KubeJS 2101 (KubeJS 7) plugin. Listed in kubejs.plugins.txt at the jar root, which only KubeJS reads, so this
 * package is never loaded when KubeJS is not installed and the mod has no hard dependency on it.
 *
 * It registers the BeeGeneratorEvents group, the BeeGenerator binding, and hooks that post the events from the
 * plain Java hooks in {@link BeeGeneratorHooks}. Events are only built when a script listens to them.
 */
public class BeeGeneratorKubeJSPlugin implements KubeJSPlugin {
	@Override
	public void init() {
		BeeGeneratorHooks.addCapacityListener(ctx -> {
			if (BeeGeneratorKubeEvents.CAPACITY.hasListeners())
				BeeGeneratorKubeEvents.CAPACITY.post(dev.latvian.mods.kubejs.script.ScriptType.SERVER, new CapacityKubeEvent(ctx));
		});
		BeeGeneratorHooks.addBeeCheckListener(ctx -> {
			if (BeeGeneratorKubeEvents.IS_POWER_BEE.hasListeners()) {
				if (BeeGeneratorKubeEvents.IS_POWER_BEE.post(dev.latvian.mods.kubejs.script.ScriptType.SERVER, new BeeCheckKubeEvent(ctx)).interruptFalse())
					ctx.setPowerBee(false);
			}
		});
		BeeGeneratorHooks.addPowerListener(ctx -> {
			if (BeeGeneratorKubeEvents.POWER.hasListeners()) {
				if (BeeGeneratorKubeEvents.POWER.post(dev.latvian.mods.kubejs.script.ScriptType.SERVER, new PowerKubeEvent(ctx)).interruptFalse())
					ctx.setCancelled(true);
			}
		});
	}

	@Override
	public void registerEvents(EventGroupRegistry registry) {
		registry.register(BeeGeneratorKubeEvents.GROUP);
	}

	@Override
	public void registerBindings(BindingRegistry bindings) {
		bindings.add("BeeGenerator", BeeGeneratorApi.class);
	}
}
