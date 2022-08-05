package com.guillaumevdn.questcreator.integration.holographicdisplays;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.gmail.filoghost.holographicdisplays.api.Hologram;
import com.gmail.filoghost.holographicdisplays.api.HologramsAPI;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.integration.holographicdisplays.object.TypeServerHolographicDisplaysCreateHologram;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceHolographicDisplays extends IntegrationInstanceQC {

	public IntegrationInstanceHolographicDisplays(Integration integration) {
		super(integration);
		// object
		registerObjectType("HOLOGRAPHICDISPLAYS_CREATE_HOLOGRAM", TypeServerHolographicDisplaysCreateHologram.class);
	}

	// ----- holograms
	private Map<String, Hologram> holograms = new HashMap<>();

	public void setHologram(String id, Location location, List<Player> players, List<String> lines, ItemStack item, Integer deleteInTicks) {
		QuestCreator.inst().operateSync(() -> {
			// remove existing
			Hologram existing = holograms.remove(id);
			if (existing != null && !existing.isDeleted()) {
				existing.delete();
			}

			// spawn new
			Hologram hologram = HologramsAPI.createHologram(QuestCreator.inst(), location);
			lines.forEach(line -> hologram.appendTextLine(line));
			hologram.getVisibilityManager().setVisibleByDefault(false);
			players.forEach(player -> hologram.getVisibilityManager().showTo(player));
			if (item != null) {
				hologram.appendItemLine(item);
			}
			holograms.put(id, hologram);

			// eventually delete later
			if (deleteInTicks != null) {
				QuestCreator.inst().operateSyncLater(() -> {
					if (!hologram.isDeleted()) {
						hologram.delete();
					}
					holograms.remove(id);
				}, null, deleteInTicks);
			}
		});
	}

	// ----- activation
	@Override
	public void deactivate() {
		QuestCreator.inst().operateSync(() -> {
			holograms.forEach((id, hologram) -> {
				if (!hologram.isDeleted()) {
					hologram.delete();
				}
			});
			holograms.clear();
		});
	}

}
