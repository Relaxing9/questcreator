package com.guillaumevdn.questcreator.task.display;

import java.util.List;
import java.util.Map;

import org.bukkit.Location;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.function.ThrowableRunnable;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.integration.holographicdisplays.element.ElementHolographicDisplaysHologram;
import com.guillaumevdn.questcreator.lib.activator.ActivatorStatus;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypePhysical;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;

/**
 * @author GuillaumeVDN
 */
public class HologramsUpdateTask implements ThrowableRunnable {

	@Override
	public void run() {
		ConfigQC.activators.values().forEach(activator -> {
			ActivatorTypePhysical physical = ObjectUtils.castOrNull(activator.getType(), ActivatorTypePhysical.class);
			if (physical != null) {
				PlayerUtils.getOnline().forEach(player -> {
					// parse stuff
					Replacer replacer = Replacer.of(player);
					Map<Object, Location> locations = physical.getKeyedLocations(activator, replacer, activator.getElementAs("hologram_location"));
					ActivatorStatus status = locations == null ? null : activator.buildStatus(player);
					ElementHolographicDisplaysHologram hologram = status == null ? null : physical.getHologram(status, activator, replacer);
					if (hologram != null) {
						// create replacer
						replacer.with("hologram update " + player.getName(), placeholder -> {
							placeholder = placeholder.toLowerCase();
							// status count
							if (placeholder.startsWith("{status_count:")) {
								QuestStatus questStatus = ObjectUtils.safeValueOf(
										placeholder.substring("{status_count:".length(), placeholder.length() - 1).toUpperCase(), QuestStatus.class);
								if (questStatus != null) {
									int count = status.countStatus(questStatus);
									if (count > 0) {
										return TextQC.integrationHolographicDisplaysActivatorHologramNoStatusCount.replace("{count}", () -> count).parseLine();
									}
								}
								return TextQC.integrationHolographicDisplaysActivatorHologramNoStatusCount.parseLine();
							}
							// status list
							if (placeholder.startsWith("{status_list:")) {
								QuestStatus questStatus = ObjectUtils.safeValueOf(
										placeholder.substring("{status_list:".length(), placeholder.length() - 1).toUpperCase(), QuestStatus.class);
								if (questStatus != null) {
									List<ElementModel> statusModels = status.getModelsWithStatus(questStatus);
									if (!statusModels.isEmpty()) {
										return TextQC.integrationHolographicDisplaysActivatorHologramStatusList
												.replace("{list}",
														() -> StringUtils.toTextString(
																TextQC.integrationHolographicDisplaysActivatorHologramStatusListSeparator.parseLine(),
																statusModels.stream()
																		.map(model -> model.getDisplayName().parse(replacer).orElse(model.getId()))))
												.parseLine();
									}
								}
								return TextQC.integrationHolographicDisplaysActivatorHologramNoStatusCount.parseLine();
							}
							// no match
							return null;
						});
						// create hologram at each location
						locations.values()
								.forEach(location -> hologram.create(location, CollectionUtils.asList(player), replacer, ConfigQC.hologramsRecalculateTicks));
					}
				});
			}
		});
	}

}
