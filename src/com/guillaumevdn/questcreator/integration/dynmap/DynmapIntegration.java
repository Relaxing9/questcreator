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

import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.model.Model;

import com.guillaumevdn.gcore.lib.integration.PluginIntegration;
import com.guillaumevdn.gcore.lib.util.Utils;

public class DynmapIntegration extends PluginIntegration {

	// base
	private DynmapAPI dynmap = null;
	private MarkerSet markerSet = null;
	private MarkerIcon icon = null;
	private List<Marker> markers = new ArrayList<Marker>();

	public DynmapIntegration(String pluginName) {
		super(pluginName);
	}

	// methods
	@Override
	public void enable() {
		// get dynmap instance
		this.dynmap = (DynmapAPI) Utils.getPlugin("dynmap");
		// icon
		this.icon = dynmap.getMarkerAPI().getMarkerIcon(QuestCreator.inst().getConfiguration().getString("dynmap_quest_marker_icon", "greenflag"));
		// register
		QuestCreator.inst().setIntegrationDynmap(this);
	}

	@Override
	public void disable() {
		// remove markers
		removeMarkers();
		// unregister
		QuestCreator.inst().setIntegrationDynmap(null);
	}

	public void reloadMarkers() {
		// remove existing markers
		removeMarkers();
		// get quests with dynmap markers
		Map<Model, Location> markersModel = new HashMap<Model, Location>();
		for (Model model : QuestCreator.inst().getModuleManager().getModels().values()) {
			Location markerLocation = model.getDynmapMarkerLocation(null);
			if (markerLocation != null) {
				markersModel.put(model, markerLocation);
			}
		}
		// create markers
		if (!markersModel.isEmpty()) {
			markerSet = dynmap.getMarkerAPI().createMarkerSet("questcreator.quests", QCLocale.MISC_QUESTCREATOR_DYNMAPMARKERNAME.getLine(), dynmap.getMarkerAPI().getMarkerIcons(), false);
			for (Model model : markersModel.keySet()) {
				Location loc = markersModel.get(model);
				markers.add(markerSet.createMarker("model_" + model.getId(), QCLocale.MISC_QUESTCREATOR_DYNMAPMARKERQUESTNAME.getLine("{name}", model.getName(null)), true, loc.getWorld().getName(), loc.getX(), loc.getY(), loc.getZ(), icon, false));
			}
			QuestCreator.inst().success("Created " + markersModel.size() + " dynmap quest marker" + Utils.getPlural(markersModel.size()));
		}
	}

	public void removeMarkers() {
		for (Marker marker : markers) {
			marker.deleteMarker();
		}
		markers.clear();
		if (markerSet != null) {
			markerSet.deleteMarkerSet();
		}
	}

}
