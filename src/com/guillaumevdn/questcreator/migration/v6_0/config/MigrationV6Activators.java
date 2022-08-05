package com.guillaumevdn.questcreator.migration.v6_0.config;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.migration.Migration;
import com.guillaumevdn.gcore.migration.YMLMigrationReading;
import com.guillaumevdn.gcore.migration.YMLMigrationWriting;
import com.guillaumevdn.questcreator.lib.quest.QuestStatus;

/**
 * @author GuillaumeVDN
 */
public final class MigrationV6Activators {

	static void migrateActivator(Migration migration, YMLMigrationReading src, String o, YMLMigrationWriting target) throws IOException {
		String type = src.readString(o + ".type", "NONE");
		if (type.equals("AUTO") || type.equals("FIRST_CONNECT")) {
			target.write("type", "AUTO");
			target.write("delay", "15 SECOND");
		}
		else if (type.equals("WORLDGUARD_REGION")) {
			target.write("type", "POSITION");
			target.write("delay", "15 SECOND");
			target.write("positions.a.type", "WORLDGUARD_REGION_INSIDE");
			target.write("positions.a.world", src.readString(o + ".world", null));
			target.write("positions.a.region", src.readString(o + ".region", null));
		}
		else if (type.equals("BLOCK")) {
			target.write("type", "POSITIONS_INTERACT");
			target.write("positions.a.type", "SINGLE");
			target.write("positions.a.location", src.readString(o + ".block", null));
			target.write("positions.a.point_tolerance", "COORDS");
			migrateSettingsPhysicalActivator(src, o, target);
		}
		else if (type.equals("ENTITY")) {
			target.write("type", "ENTITIES");
			target.write("entity_names", src.readStringList(o + ".name", null));
			migrateSettingsPhysicalActivator(src, o, target);
		}
		else if (type.equals("CITIZENS_NPC")) {
			target.write("type", "CITIZENS_NPCS");
			target.write("npcs", src.readStringList(o + ".id", null));
			migrateSettingsPhysicalActivator(src, o, target);
		}
		else if (type.equals("NPC")) {
			target.write("type", "GCORE_NPCS");
			target.write("npcs", src.readStringList(o + ".id", null));
			migrateSettingsPhysicalActivator(src, o, target);
		}
		else {
			migration.error(">> Activator type " + type + " don't exist anymore, skipping");
			return;  // don't save if unknown type
		}
		migration.countMod();
	}

	private static void migrateSettingsPhysicalActivator(YMLMigrationReading src, String o, YMLMigrationWriting target) throws IOException {
		// interaction
		target.write("interaction_clicks", src.readStringList(o + ".interaction_click", CollectionUtils.asList("RIGHT_CLICK", "LEFT_CLICK")));
		target.write("sneak_click_cancel", src.readBoolean(o + ".sneak_click_cancel", false));
		// particle
		if (src.contains(o + ".particle_offy")) {
			target.write("particles_location.vertical_offset", src.readDouble(o + ".particle_offy", 0));
		}
		for (QuestStatus status : QuestStatus.values()) {
			String particle = src.readString(o + ".particle_" + status.name().toLowerCase(), "NONE");
			if (!particle.equalsIgnoreCase("NONE")) {
				target.write("particles." + status.name(), MigrationV6Config.ensureSimpleParticleScriptExistence(particle));
			}
		}
		// gui
		if (src.contains(o + ".custom_gui")) {
			target.write("custom_gui", src.readString(o + ".custom_gui", null));
		} else {
			List<QuestStatus> showStatus = new ArrayList<>();
			for (QuestStatus status : QuestStatus.values()) {
				if (src.readBoolean(o + ".gui_show_quest_" + status.name().toLowerCase(), true)) {
					showStatus.add(status);
				}
			}
			target.write("gui_show_status", showStatus);
			target.write("required_gui_quests", src.readString(o + ".min_quests_for_gui", "1"));
		}
	}

}
