package com.guillaumevdn.questcreator.task.activator;

import java.util.List;
import java.util.Map;

import org.bukkit.Location;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.lib.activator.ActivatorType;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypePhysical;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypes;
import com.guillaumevdn.questcreator.lib.element.container.ActiveDialog;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;

/**
 * @author GuillaumeVDN
 */
public class DialogAutoStartTask implements ThrowableRunnable {

	@Override
	public void run() {
		// physical activators
		for (ActivatorType type : ActivatorTypes.inst().values()) {
			ObjectUtils.ifCanBeCasted(type, ActivatorTypePhysical.class, physical -> {
				CollectionUtils.iterateNonNullValues(ConfigQC.activatorsByType.get(type), (activator, it) -> {
					PlayerUtils.getOnline().forEach(player -> {
						// there's a dialog already
						ActiveDialog dialog = physical.activeDialogs.computeIfAbsent(player, __ -> new RWWeakHashMap<>(5, 1f)).get(activator);
						if (dialog != null) {
							return;
						}
						// too far away to consider a dialog
						Replacer replacer = Replacer.justPlayer(player);
						Map<Object, Location> locs = physical.getKeyedLocations(activator, replacer);
						if (locs == null || locs.isEmpty() || !locs.values().stream()
								.anyMatch(loc -> loc.getWorld().equals(player.getWorld()) && loc.distance(player.getLocation()) <= 32d)) {
							return;
						}
						// no model, or no dialog
						ElementModel model = activator.findFirstModelWithStatus(player, QuestStatus.AVAILABLE);
						List<String> dialogMessages = model == null ? null : model.getActivatorsDialog().parse(replacer).orNull();
						if (dialogMessages == null) {
							return;
						}
						Double autoStartDistance = model.getActivatorsDialogAutoStartDistance().parse(replacer).orNull();
						if (autoStartDistance == null) {
							return;
						}
						// too far from NPC for this particular dialog
						if (!locs.values().stream()
								.anyMatch(loc -> loc.getWorld().equals(player.getWorld()) && loc.distance(player.getLocation()) <= autoStartDistance)) {
							return;
						}
						// start dialog
						physical.startDialog(activator, model, dialogMessages, player);
					});
				});
			});
		}
	}

}
