package com.guillaumevdn.questcreator.integration.dynmap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Location;
import org.dynmap.DynmapAPI;
import org.dynmap.markers.Marker;
import org.dynmap.markers.MarkerIcon;
import org.dynmap.markers.MarkerSet;

import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.plugin.PluginUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.integration.IntegrationInstanceQC;
import com.guillaumevdn.questcreator.lib.model.ElementModel;

/**
 * @author GuillaumeVDN
 */
public class IntegrationInstanceDynmap extends IntegrationInstanceQC {

	private DynmapAPI dynmap = null;
	private MarkerSet markerSet = null;
	private MarkerIcon icon = null;
	private List<Marker> markers = new ArrayList<>();

	public IntegrationInstanceDynmap(Integration integration) {
		super(integration);
		dynmap = (DynmapAPI) PluginUtils.getPlugin("dynmap");
	}

	// ----- activation
	@Override
	public boolean activate() {
		if (!super.activate()) {
			return false;
		}
		this.icon = dynmap.getMarkerAPI().getMarkerIcon(ConfigQC.dynmapQuestMarkerIcon);
		return true;
	}

	@Override
	public void deactivate() {
		super.deactivate();
		removeMarkers();
	}

	// ----- markers
	public void createMarkers() {
		// remove existing markers
		removeMarkers();
		// get quests with dynmap markers
		Map<ElementModel, Pair<Location, Text>> modelsMarkers = new HashMap<>();
		for (ElementModel model : ConfigQC.models.values()) {
			Location location = model.getDynmapMarker().getLocation().parseGeneric().orNull();
			Text text = model.getDynmapMarker().getText().parseGeneric().orNull();
			if (location != null && text != null) {
				modelsMarkers.put(model, Pair.of(location, text));
			}
		}
		// create markers
		if (!modelsMarkers.isEmpty()) {
			markerSet = dynmap.getMarkerAPI().createMarkerSet("questcreator.quests", TextQC.integrationDynmapMarkerSetName.parseLine(),
					dynmap.getMarkerAPI().getMarkerIcons(), false);
			modelsMarkers.forEach((model, pair) -> {
				Location loc = pair.getA();
				markers.add(markerSet.createMarker("model_" + model.getId(),
						pair.getB().replace("{quest}", () -> model.getDisplayName().parseGeneric().orElse(model.getId())).parseLine(), true,
						loc.getWorld().getName(), loc.getX(), loc.getY(), loc.getZ(), icon, false));
				QuestCreator.inst().getMainLogger().info("Created dynmap marker for quest model " + model.getId());
			});
		}
	}

	public void removeMarkers() {
		markers.forEach(Marker::deleteMarker);
		markers.clear();
		if (markerSet != null) {
			markerSet.deleteMarkerSet();
		}
	}

}
