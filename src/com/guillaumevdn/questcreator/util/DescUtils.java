package com.guillaumevdn.questcreator.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

import org.bukkit.command.CommandSender;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.messenger.Messenger;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.ListParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.PrimitiveParseable;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnumList;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.versioncompat.sound.Sound;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;

/**
 * @author GuillaumeVDN
 */
public class DescUtils {

	public static enum DescType {

		OBJECT_LIST("list_objects.yml", "list_objects_wiki.txt"),
		CONDITION_LIST("list_conditions.yml", "list_conditions_wiki.txt"),
		SOUND_LIST("list_sounds.yml", null);

		private String fileNormal, fileWiki;

		private DescType(String fileNormal, String fileWiki) {
			this.fileNormal = fileNormal;
			this.fileWiki = fileWiki;
		}

	}

	public static boolean describe(DescType descType, boolean forWiki, CommandSender sender) {
		if (descType == null || (descType.fileWiki == null && forWiki)) {
			return false;
		}
		// describe
		List<String> lines = null;
		// object list
		if (descType.equals(DescType.OBJECT_LIST)) {
			if (forWiki) {
				lines = Utils.asList("## All object types\n\n");
				for (QObjectType type : Utils.asSortedList(QObjectType.values())) {
					lines.add(type.getId() + "\n");
				}
				lines.add("\n");
				lines.addAll(Utils.asList("## Detailed object types\n\n*This list was generated automatically from the in-game editor. If you find any incoherence, please report it on discord.*\n"));
			} else {
				lines = Utils.asList("# All object types\n\ntypes:");
				for (QObjectType type : Utils.asSortedList(QObjectType.values())) {
					lines.add("- " + type.getId());
				}
				lines.add("\n# Detailed object types\n# This list was generated automatically from the in-game editor. If you find any incoherence, please report it on discord.\n\n\n");
			}
			for (QObjectType type : Utils.asSortedList(QObjectType.values())) {
				try {
					ConfigData data = new ConfigData(QuestCreator.inst(), "fake object " + type.getId(), new YMLConfiguration(QuestCreator.inst(), new File(GCore.inst().getDataFolder() + "/data/temp/fake_config.yml"), null, true, false), "object", true);
					QObject inst = type.createNew("object", null, data, false, false, -1, null, null);
					if (inst == null) continue;
					inst.load(data);
					lines.add(forWiki ? "### " + type.getId() + "\n" : "# " + type.getId() + "\n");
					CPLocation loc = inst.getLocation();
					lines.add((type.isPlayerRunObject() ? "This object is something that the quest players will have to do.\n" : "This object is something that the server will do for the quest players.\n")
							+ ("Setting `location` is " + (loc == null ? "useless" : (loc.isMandatory() ? "required" : "optional")) + " for this object.\n")
							+ (forWiki ? "\n" : "\n\n\n"));
					if (forWiki) lines.add("```YAML");
					lines.add("object:");
					lines.add("  # ... generic settings here");
					describeComponent(inst, lines, "  ", false);
					lines.add(forWiki ? "```\n" : "");
					lines.add(forWiki ? "*Here's a compact version to copy/paste it quickly.*" : "# Here's a compact version to copy/paste it quickly\n\n");
					if (forWiki) lines.add("```YAML");
					lines.add("      object:");
					describeComponent(inst, lines, "        ", true);
					lines.add(forWiki ? "```\n" : "\n\n\n");
				} catch (Throwable exception) {
					if (forWiki) {
						exception.printStackTrace();
						Messenger.send(sender, Messenger.Level.SEVERE_INFO, "QuestCreator", "Skipped type " + type.getId());
					}
					return false;
				}
			}
		}
		// condition list
		else if (descType.equals(DescType.CONDITION_LIST)) {
			if (forWiki) {
				lines = Utils.asList("## All condition types\n\n");
				for (ConditionType type : Utils.asSortedList(ConditionType.values())) {
					lines.add(type.getId() + "\n");
				}
				lines.add("\n");
				lines.addAll(Utils.asList("## Detailed condition types\n\n*This list was generated automatically from the in-game editor. If you find any incoherence, please report it on discord.*\n"));
			} else {
				lines = Utils.asList("# All condition types\n\ntypes:");
				for (ConditionType type : Utils.asSortedList(ConditionType.values())) {
					lines.add("- " + type.getId());
				}
				lines.add("\n# Detailed condition types\n# This list was generated automatically from the in-game editor. If you find any incoherence, please report it on discord.\n\n\n");
			}
			for (ConditionType type : Utils.asSortedList(ConditionType.values())) {
				try {
					ConfigData data = new ConfigData(QuestCreator.inst(), "fake condition " + type.getId(), new YMLConfiguration(QuestCreator.inst(), new File(GCore.inst().getDataFolder() + "/data/temp/fake_config.yml"), null, true, false), "object", true);
					Condition inst = type.createNew("condition", null, data, false, false, -1, null, null);
					if (inst == null) continue;
					inst.load(data);
					lines.add(forWiki ? "### " + type.getId() + "\n" : "# " + type.getId() + "\n\n\n");
					if (forWiki) lines.add("```YAML");
					lines.add("condition:");
					lines.add("  # ... generic settings here");
					describeComponent(inst, lines, "  ", false);
					lines.add(forWiki ? "```\n" : "");
					lines.add(forWiki ? "*Here's a compact version to copy/paste it quickly.*" : "# Here's a compact version to copy/paste it quickly\\n\\n");
					if (forWiki) lines.add("```YAML");
					lines.add("      condition:");
					describeComponent(inst, lines, "        ", true);
					lines.add(forWiki ? "```\n" : "\n\n\n");
				} catch (Throwable exception) {
					if (forWiki) {
						exception.printStackTrace();
						Messenger.send(sender, Messenger.Level.SEVERE_INFO, "QuestCreator", "Skipped type " + type.getId());
					}
					return false;
				}
			}
		}
		// sound list
		else if (descType.equals(DescType.SOUND_LIST)) {
			lines = new ArrayList<String>();
			for (Sound sound : Sound.values()) {
				lines.add(sound.name() + "<br>");
			}
		}
		// export
		if (lines != null) {
			try {
				File file = new File(QuestCreator.inst().getDataFolder() + "/" + (forWiki ? descType.fileWiki : descType.fileNormal));
				file.createNewFile();
				BufferedWriter writer = new BufferedWriter(new FileWriter(file));
				for (String line : lines) {
					writer.write(line + "\n");
				}
				writer.close();
				Messenger.send(sender, Messenger.Level.NORMAL_SUCCESS, "QuestCreator", "Generated file </plugins/QuestCreator/" + file.getName() + ">.");
				return true;
			} catch (Throwable ignored) {
				return false;
			}
		}
		// fail
		return false;
	}

	private static void describeComponent(Parseable component, List<String> lines, String spaces, boolean compact) {
		// list
		if (component instanceof ListParseable) {
			ListParseable<? extends Parseable> list = (ListParseable<? extends Parseable>) component;
			list.createElement("1");
			for (Parseable child : Utils.asSortedList(list.getElements().values())) {
				lines.add(spaces + child.getId() + ":" + (compact ? "" : " # sample"));
				describeComponent(child, lines, spaces + "  ", compact);
			}
		}
		// container
		else if (component instanceof ContainerParseable) {
			// type for object and condition
			if (component instanceof QObject) {
				lines.add(spaces + "type: " + ((QObject) component).getType().getId());
			} else if (component instanceof Condition) {
				lines.add(spaces + "type: " + ((Condition) component).getType().getId());
			}
			// find primitives
			ContainerParseable container = (ContainerParseable) component;
			List<PrimitiveParseable> primitives = new ArrayList<PrimitiveParseable>();
			List<Parseable> others = new ArrayList<Parseable>();
			List<String> generic = Utils.asList("name", "progress_name", "goto", "message", "post_message", "wait", "chance", "forbidden", "sound", "post_sound", "location");
			for (Parseable comp : container.getComponents().values()) {
				if (component instanceof QObject && generic.contains(comp.getId())) continue;
				if (comp instanceof PrimitiveParseable) primitives.add((PrimitiveParseable) comp);
				else others.add(comp);
			}
			// describe primitives first
			List<String> lists = Utils.asList("PPEnumList", "PPMatList", "PPStringList", "PPText");
			for (PrimitiveParseable primitive : Utils.asSortedList(primitives)) {
				if (!compact) lines.add(spaces + "# " + primitive.getId() + " (" + primitive.getTypeName() + ", " + (primitive.isMandatory() ? "mandatory" : "optional") + ") : " + Utils.uncapitalizeFirstLetter(Utils.asNiceString(Utils.unformat(primitive.getEditorDescription()), true).replace(",  ", " ")).replace("nBT", "NBT"));
				// single setting
				if (!lists.contains(primitive.getClass().getSimpleName())) {
					if (primitive instanceof PPEnum<?>) {
						List<String> values = Utils.emptyList();
						int i = 0;
						for (Enum<?> value : ((PPEnum<?>) primitive).getEnumClass().getEnumConstants()) {
							if (++i == 15) {
								values.add("...");
								break;
							}
							values.add(value.name());
						}
						if (!compact) lines.add(spaces + "# possible values : " + Utils.asNiceString(values, true));
					}
					lines.add(spaces + primitive.getId() + ": '" + (primitive.getDefaultValue() == null || primitive.getDefaultValue().isEmpty() || ((String) primitive.getDefaultValue().get(0)).isEmpty() ? "VALUE" : primitive.getDefaultValue().get(0)) + "'");
				}
				// list setting
				else {
					if (primitive instanceof PPEnumList<?>) {
						List<String> values = Utils.emptyList();
						int i = 0;
						for (Enum<?> value : ((PPEnumList<?>) primitive).getEnumClass().getEnumConstants()) {
							if (++i == 15) {
								values.add("...");
								break;
							}
							values.add(value.name());
						}
						if (!compact) lines.add(spaces + "# possible values : " + Utils.asNiceString(values, true));
					}
					lines.add(spaces + primitive.getId() + ":" + (primitive.getDefaultValue() != null && !primitive.getDefaultValue().isEmpty() ? "" : " []"));
					if (primitive.getDefaultValue() != null && !primitive.getDefaultValue().isEmpty()) {
						for (String def : (List<String>) primitive.getDefaultValue()) {
							lines.add(spaces + "  - '" + def + "'");
						}
					}
				}
			}
			// describe others
			for (Parseable other : Utils.asSortedList(others)) {
				if (!compact) lines.add(spaces + "# " + other.getId() + " (" + Utils.separateOnCaps(other.getClass().getSimpleName()) + ", " + (other.isMandatory() ? "mandatory" : "optional") + ") : " + Utils.uncapitalizeFirstLetter(Utils.asNiceString(Utils.unformat(other.getEditorDescription()), true).replace(",  ", " ")));
				lines.add(spaces + other.getId() + ":");
				describeComponent(other, lines, spaces + "  ", compact);
			}
		}
	}

}
