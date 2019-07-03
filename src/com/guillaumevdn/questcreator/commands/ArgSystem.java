package com.guillaumevdn.questcreator.commands;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryType.SlotType;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.event.PlayerCraftedItemEvent;
import com.guillaumevdn.gcore.lib.material.Mat;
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
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.api.QuestDivergeEvent;
import com.guillaumevdn.questcreator.data.ObjectProgression;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.object.Divergence;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.type.ObjectDiverge;
import com.guillaumevdn.questcreator.quest.QuestAwaiting;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;
import com.guillaumevdn.questcreator.util.parseable.list.LPDivergence;

public class ArgSystem extends CommandArgument {

	private static final Param paramAction = new Param(Utils.asList("action", "a"), null, null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), null, null, false, false);
	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), null, null, false, false);
	private static final Param paramBranch = new Param(Utils.asList("branch", "b"), null, null, false, false);
	private static final Param paramObject = new Param(Utils.asList("object", "o"), null, null, false, false);
	private static final Param paramChoice = new Param(Utils.asList("divergence", "d"), null, null, false, false);
	private static final Param paramLeader = new Param(Utils.asList("leader", "l"), null, null, false, false);
	private static final Param paramWikitype = new Param(Utils.asList("wikitype", "wt"), null, null, false, false);
	private static final Param paramFakecraft = new Param(Utils.asList("fakecraft", "fc"), null, null, false, false);

	public ArgSystem() {
		super(QuestCreator.inst(), Utils.asList("system"), null, null, false, paramAction, paramPlayer, paramQuest, paramBranch, paramObject, paramChoice, paramLeader, paramWikitype, paramFakecraft);
	}

	@Override
	public void perform(CommandCall call) {
		String action = paramAction.getString(call);
		if (action != null) {
			Player player = paramPlayer.has(call) ? paramPlayer.getPlayer(call, false) : null;
			// diverge (here "player" is the guy who chooses)
			if (action.equalsIgnoreCase("diverge")) {
				UserInfo user = new UserInfo(player);
				Quest quest = QuestCreator.inst().getData().getQuests().getElement(user, paramQuest.getString(call));
				String branchId = paramBranch.getString(call);
				String objectId = paramObject.getString(call);
				String divergenceId = paramChoice.getString(call);
				if (player != null && quest != null && branchId != null && objectId != null && divergenceId != null) {
					if (quest.hasRole(user, QuestUserRole.LEADER)) {
						QObject object = quest.getValidBranchObject(branchId, objectId);
						if (Utils.instanceOf(object, ObjectDiverge.class)) {
							ObjectDiverge objectChoice = (ObjectDiverge) object;
							ObjectProgression progress = quest.getCurrentBranch(branchId).getActiveObject().getObjectProgression().get(objectId);
							// choose
							LPDivergence divergences = objectChoice.getChoices();
							Divergence divergence = divergences.getElements().get(divergenceId);
							if (divergence != null && progress != null && !progress.isComplete()) {
								Bukkit.getPluginManager().callEvent(new QuestDivergeEvent(quest, objectChoice, divergence, player));
								return;
							}
						}
					}
				}
			}
			// coop action (here "player" is the guy who accepts)
			else if (action.equalsIgnoreCase("coopAccept")) {
				Player leader = paramLeader.getPlayer(call, false);
				QuestAwaiting awaiting = QuestCreator.inst().getQuestManager().getAwaitingQuestWhereLeader(leader);
				if (awaiting != null) {
					Integer max = awaiting.getModel().getMaxPlayers(leader);
					if (max > 0 && awaiting.getPlayersCount() >= max) {
						QCLocale.MSG_QUESTCREATOR_COOPQUESTFULL.send(player, "{quest}", awaiting.getModel().getName(leader));
						return;
					}
					if (awaiting.isPlayer(player)) {
						QCLocale.MSG_QUESTCREATOR_COOPQUESTALREADYSELF.send(player, "{quest}", awaiting.getModel().getName(leader));
						return;
					}
					QuestAwaiting currentAwaiting = QuestCreator.inst().getQuestManager().getAwaitingQuest(player);
					if (currentAwaiting != null) {
						currentAwaiting.leave(player);
					}
					awaiting.join(player);
					return;
				}
			}
			// fake craft action
			else if (action.equalsIgnoreCase("fakecraft")) {
				if (paramFakecraft.has(call)) {
					String raw = paramFakecraft.getString(call);
					Mat mat = raw.contains(",") ? Mat.from(raw.split(",")[0], Integer.parseInt(raw.split(",")[1])) : Mat.from(raw, 0);
					Map<Integer, ItemStack> crafted = Utils.asMap(34, mat.getNewCurrentStack());
					PlayerCraftedItemEvent event = new PlayerCraftedItemEvent(new CraftItemEvent(null, call.getSenderAsPlayer().getOpenInventory(), SlotType.CONTAINER, 34, ClickType.LEFT, InventoryAction.PICKUP_ONE), crafted);
					call.getSender().sendMessage("§cEvent called");
					Bukkit.getPluginManager().callEvent(event);
					return;
				}
			}
			// gen wiki action
			else if (action.equalsIgnoreCase("genwiki")) {
				if (paramWikitype.has(call)) {
					String wikiType = paramWikitype.getString(call);
					List<String> lines = null;
					// object list
					if (wikiType.equals("objectlist")) {
						lines = Utils.asList("## Object types\n\n*This list was generated automatically from the in-game editor. If you find any incoherence, please report it on discord.*\n");
						for (QObjectType type : Utils.asSortedList(QObjectType.values())) {
							try {
								ConfigData data = new ConfigData(QuestCreator.inst(), "fake object " + type.getId(), new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/fakeobjectconfig.yml"), null, true, false), "object");
								QObject inst = type.createNew("object", null, data, false, false, -1, null, null);
								if (inst == null) continue;
								inst.load(data);
								lines.add("### " + type.getId() + "\n");
								lines.add(type.isPlayerRunObject() ? "This object is something that the quest players will have to do.\n" : "This object is something that the server will do for the quest players.\n");
								lines.add("```YAML");
								lines.add("object:");
								lines.add("  # ... generic settings here");
								wikiDesc(inst, lines, "  ", false);
								lines.add("```\n");
								lines.add("*Here's a compact version to copy/paste it quickly.*");
								lines.add("```YAML");
								lines.add("      object:");
								wikiDesc(inst, lines, "        ", true);
								lines.add("```\n");
								CPLocation loc = inst.getLocation();
								lines.add("Setting `location` is " + (loc == null ? "useless" : (loc.isMandatory() ? "required" : "optional")) + " for this object.\n");
							} catch (Throwable exception) {
								exception.printStackTrace();
								Messenger.send(call.getSender(), Messenger.Level.SEVERE_INFO, "QuestCreator", "Skipped type " + type.getId());
							}
						}
					}
					// condition list
					else if (wikiType.equals("conditionlist")) {
						lines = Utils.asList("## Condition types\n\n*This list was generated automatically from the in-game editor. If you find any incoherence, please report it on discord.*\n");
						for (ConditionType type : Utils.asSortedList(ConditionType.values())) {
							try {
								Condition inst = type.createNew("condition", null, new ConfigData(QuestCreator.inst(), "fake condition " + type.getId(), new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/fakeconditionconfig.yml"), null, true, false), "condition"), false, false, -1, null, null);
								if (inst == null) continue;
								lines.add("### " + type.getId() + "\n");
								lines.add("```YAML");
								lines.add("condition:");
								lines.add("  # ... generic settings here");
								wikiDesc(inst, lines, "  ", false);
								lines.add("```\n");
								lines.add("*Here's a compact version to copy/paste it quickly.*");
								lines.add("```YAML");
								lines.add("      condition:");
								wikiDesc(inst, lines, "        ", true);
								lines.add("```\n");
							} catch (Throwable exception) {
								exception.printStackTrace();
								Messenger.send(call.getSender(), Messenger.Level.SEVERE_INFO, "QuestCreator", "Skipped type " + type.getId());
							}
						}
					}
					// sound list
					else if (wikiType.equals("soundlist")) {
						lines = new ArrayList<String>();
						for (Sound sound : Sound.values()) {
							lines.add(sound.name() + "<br>");
						}
					}
					// export
					if (lines != null) {
						try {
							File file = new File(QuestCreator.inst().getDataFolder() + "/wiki_" + wikiType.toLowerCase() + ".txt");
							file.createNewFile();
							BufferedWriter writer = new BufferedWriter(new FileWriter(file));
							for (String line : lines) {
								writer.write(line + "\n");
							}
							writer.close();
							Messenger.send(call.getSender(), Messenger.Level.NORMAL_SUCCESS, "QuestCreator", "Generated wiki (" + wikiType + ") to </plugins/QuestCreator/" + file.getName() + ">.");
							return;
						} catch (Throwable ignored) {}
					}
				}
			}
			// unknown action
			GLocale.MSG_GENERIC_INVALIDACTION.send(player == null || player.equals(call.getSender()) ? call.getSender() : Utils.asList(call.getSender(), player), "{plugin}", QuestCreator.inst().getName(), "{action}", action);
		}
	}

	private void wikiDesc(Parseable component, List<String> lines, String spaces, boolean compact) {
		// list
		if (component instanceof ListParseable) {
			ListParseable<? extends Parseable> list = (ListParseable<? extends Parseable>) component;
			list.createElement("1");
			for (Parseable child : Utils.asSortedList(list.getElements().values())) {
				lines.add(spaces + child.getId() + ":" + (compact ? "" : " # sample"));
				wikiDesc(child, lines, spaces + "  ", compact);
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
				wikiDesc(other, lines, spaces + "  ", compact);
			}
		}
	}

}
