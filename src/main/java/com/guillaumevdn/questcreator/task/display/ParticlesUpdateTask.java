package com.guillaumevdn.questcreator.task.display;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.concurrency.RWHashMap;
import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.particlescript.MultipleBasedParticleScriptExecution;
import com.guillaumevdn.gcore.lib.particlescript.ParticleScript;
import com.guillaumevdn.gcore.lib.particlescript.ParticleScriptExecution;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypePhysical;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;

/**
 * @author GuillaumeVDN
 */
public class ParticlesUpdateTask implements ThrowableRunnable {

	private long ticks = -1L;
	private Map<ElementActivator, WeakHashMap<Player, ParticleScript>> activatorsCache = new HashMap<>(10, 1f);
	private Map<ElementActivator, WeakHashMap<Player, MultipleBasedParticleScriptExecution<Object>>> activatorsExecutions = new HashMap<>(10, 1f);

	private static RWHashMap<ParticleScriptExecution, List<Player>> otherScripts = new RWHashMap<>(10, 1f);

	public static void startOther(ParticleScript script, List<Player> players, Supplier<Location> baseLocation, boolean autoLoop) {
		otherScripts.put(new ParticleScriptExecution(QuestCreator.inst(), script, autoLoop) {

			@Override
			public Location getBaseLocation() {
				return baseLocation.get();
			}

		}, players);
	}

	private static final Map<Object, Location> EMPTY = new HashMap<>();

	@Override
	public void run() {
		// recalculate valuesCache for activators
		if (++ticks % ConfigQC.particlesUpdateRecalculateTicks == 0L) {
			// - don't clear executions here ; it'll automatically change below
			ConfigQC.activators.values().forEach(activator -> {
				ActivatorTypePhysical physical = ObjectUtils.castOrNull(activator.getType(), ActivatorTypePhysical.class);
				if (physical != null) {
					WeakHashMap<Player, ParticleScript> scriptCache = activatorsCache.computeIfAbsent(activator, __ -> new WeakHashMap<>(5, 1f));
					PlayerUtils.getOnline().forEach(player -> {
						ParticleScript script = physical.getParticleScript(activator.buildStatus(player), activator, Replacer.justPlayer(player));
						if (script != null) {
							scriptCache.put(player, script);
						} else {
							scriptCache.remove(player);
						}
					});
				}
			});
		}

		// display particles
		activatorsCache.forEach((activator, scriptCache) -> {
			WeakHashMap<Player, MultipleBasedParticleScriptExecution<Object>> executionCache = activatorsExecutions.computeIfAbsent(activator,
					__ -> new WeakHashMap<>(5, 1f));
			scriptCache.forEach((player, script) -> {
				// maybe init execution
				MultipleBasedParticleScriptExecution<Object> execution = executionCache.get(player);
				if (execution == null) {
					executionCache.put(player, execution = new MultipleBasedParticleScriptExecution<>(QuestCreator.inst(), script, () -> {
						Map<Object, Location> map = ((ActivatorTypePhysical) activator.getType()).getKeyedLocations(activator, Replacer.justPlayer(player),
								activator.getElementAs("particles_location"));
						if (map == null) {
							return EMPTY; // apparently happens sometimes
						}
						CollectionUtils.iterate(map.entrySet(), (next, it) -> {
							if (!player.getWorld().equals(next.getValue().getWorld())) {
								it.remove();
							}
						});
						return map;
					}, true));
				}
				// ... or update script, if changed due to recalculation
				else {
					execution.setScript(script);
				}
				// update execution
				execution.update(CollectionUtils.asList(player), true);
			});
		});

		// update other scripts
		otherScripts.iterateAndModify((exec, players, iter) -> {
			if (exec.update(players, true)) {
				iter.remove();
			}
		});
	}

}
