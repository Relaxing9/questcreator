package be.pyrrh4.questcreator.commands;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryType.SlotType;
import org.bukkit.inventory.ItemStack;

import be.pyrrh4.pyrcore.PCLocale;
import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.command.CommandArgument;
import be.pyrrh4.pyrcore.lib.command.CommandCall;
import be.pyrrh4.pyrcore.lib.command.Param;
import be.pyrrh4.pyrcore.lib.event.PlayerCraftedItemEvent;
import be.pyrrh4.pyrcore.lib.loadable.AbstractListSetting;
import be.pyrrh4.pyrcore.lib.loadable.AbstractSetting;
import be.pyrrh4.pyrcore.lib.loadable.AbstractUniqueSetting;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.LoadableListSetting;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnumList;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.messenger.Messenger;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.api.QuestDivergeEvent;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.ConditionListSetting;
import be.pyrrh4.questcreator.loadable.setting.complex.DivergenceListSetting;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.condition.Condition;
import be.pyrrh4.questcreator.model.condition.ConditionType;
import be.pyrrh4.questcreator.model.object.Divergence;
import be.pyrrh4.questcreator.model.object.QObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.object.type.ObjectDiverge;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import be.pyrrh4.questcreator.quest.QuestAwaiting;

public class ArgSystem extends CommandArgument {

	private static final Param paramAction = new Param(Utils.asList("action", "a"), null, null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), null, null, false, false);
	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), null, null, false, false);
	private static final Param paramBranch = new Param(Utils.asList("branch", "b"), null, null, false, false);
	private static final Param paramObject = new Param(Utils.asList("object", "o"), null, null, false, false);
	private static final Param paramDivergence = new Param(Utils.asList("divergence", "d"), null, null, false, false);
	private static final Param paramLeader = new Param(Utils.asList("leader", "l"), null, null, false, false);
	private static final Param paramWikitype = new Param(Utils.asList("wikitype", "wt"), null, null, false, false);
	private static final Param paramFakecraft = new Param(Utils.asList("fakecraft", "fc"), null, null, false, false);

	public ArgSystem() {
		super(QuestCreator.inst(), Utils.asList("system"), null, null, false, paramAction, paramPlayer, paramQuest, paramBranch, paramObject, paramDivergence, paramLeader, paramWikitype, paramFakecraft);
	}

	@Override
	public void perform(CommandCall call) {
		String action = paramAction.getString(call);
		if (action != null) {
			Player player = paramPlayer.has(call) ? paramPlayer.getPlayer(call, false) : null;
			// diverge (here "player" is the guy who chooses)
			if (action.equalsIgnoreCase("diverge")) {
				PCUser user = new PCUser(player);
				Quest quest = QuestCreator.inst().getData().getQuests().getElement(user, paramQuest.getString(call));
				String branchId = paramBranch.getString(call);
				String objectId = paramObject.getString(call);
				String divergenceId = paramDivergence.getString(call);
				if (player != null && quest != null && branchId != null && objectId != null && divergenceId != null) {
					if (quest.hasRole(user, QuestUserRole.LEADER)) {
						QObject object = quest.getValidBranchObject(branchId, objectId);
						if (Utils.instanceOf(object, ObjectDiverge.class)) {
							ObjectDiverge objectDivergence = (ObjectDiverge) object;
							ObjectProgression progress = quest.getCurrentBranch(branchId).getObjectProgression(objectId);
							// choose
							DivergenceListSetting divergences = objectDivergence.getChoices();
							Divergence divergence = divergences.list().get(divergenceId);
							if (divergence != null && progress != null && !progress.isComplete()) {
								Bukkit.getPluginManager().callEvent(new QuestDivergeEvent(quest, objectDivergence, divergence, player));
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
								QObject inst = type.createNew(new Loadable<Object>(null, "parent", false, null, null) {}, "object").getResult();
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
								LocationSetting loc = inst.getLocation();
								lines.add("Setting `location` is " + (loc == null ? "useless" : (loc.loadMandatory() ? "required" : "optional")) + " for this object.\n");
							} catch (Throwable ignored) {
								Messenger.send(call.getSender(), Messenger.Level.SEVERE_INFO, "QuestCreator", "Skipped type " + type.getId());
							}
						}
					}
					// condition list
					else if (wikiType.equals("conditionlist")) {
						lines = Utils.asList("## Condition types\n\n*This list was generated automatically from the in-game editor. If you find any incoherence, please report it on discord.*\n");
						for (ConditionType type : Utils.asSortedList(ConditionType.values())) {
							try {
								Condition inst = type.createNew(new Loadable<Object>(null, "parent", false, null, null) {}, "condition").getResult();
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
							} catch (Throwable ignored) {
								Messenger.send(call.getSender(), Messenger.Level.SEVERE_INFO, "QuestCreator", "Skipped type " + type.getId());
							}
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
			PCLocale.MSG_GENERIC_INVALIDACTION.send(player == null || player.equals(call.getSender()) ? call.getSender() : Utils.asList(call.getSender(), player), "{plugin}", QuestCreator.inst().getName(), "{action}", action);
		}
	}

	private void wikiDesc(Loadable<?> loadable, List<String> lines, String spaces, boolean compact) {
		// list of something
		if (loadable instanceof LoadableListSetting<?>) {
			LoadableListSetting<?> list = (LoadableListSetting<?>) loadable;
			//lines.add(spaces.substring(2) + "# " + list.getId() + " (" + Utils.separateOnCaps(list.getClass().getSimpleName()) + ", " + (list.isMandatory() ? "mandatory" : "optional") + ") : " + Utils.uncapitalizeFirstLetter(Utils.asNiceString(Utils.unformat(list.getDescription()), true).replace(",  ", " ")));
			//lines.add(spaces.substring(2) + list.getId() + ":");
			list.addSample();
			for (Loadable<?> child : Utils.asSortedList(list.list().values())) {
				lines.add(spaces + child.getId() + ":" + (compact ? "" : " # sample"));
				wikiDesc(child, lines, spaces + "  ", compact);
			}
		}
		// list of conditions
		else if (loadable instanceof ConditionListSetting) {
			ConditionListSetting list = (ConditionListSetting) loadable;
			//lines.add(spaces.substring(2) + "# " + list.getId() + " (" + Utils.separateOnCaps(list.getClass().getSimpleName()) + ", " + (list.isMandatory() ? "mandatory" : "optional") + ") : " + Utils.uncapitalizeFirstLetter(Utils.asNiceString(Utils.unformat(list.getDescription()), true).replace(",  ", " ")));
			//lines.add(spaces.substring(2) + list.getId() + ":");
			list.addSample();
			for (Condition child : Utils.asSortedList(list.list().values())) {
				lines.add(spaces + child.getId() + ":" + (compact ? "" : " # sample"));
				wikiDesc(child, lines, spaces + "  ", compact);
			}
		}
		// regular loadable
		else {
			if (loadable instanceof QObject) {
				lines.add(spaces + "type: " + ((QObject) loadable).getType().getId());
			} else if (loadable instanceof Condition) {
				lines.add(spaces + "type: " + ((Condition) loadable).getType().getId());
			}
			for (AbstractSetting<?> setting : Utils.asSortedList(loadable.getSettings().values())) {
				if (loadable instanceof QObject && Utils.asList("name", "progress_name", "goto", "message", "post_message", "wait", "chance", "forbidden").contains(setting.getId())) continue;
				if (!compact) lines.add(spaces + "# " + setting.getId() + " (" + setting.getTypeName() + ", " + (setting.isMandatory() ? "mandatory" : "optional") + ") : " + Utils.uncapitalizeFirstLetter(Utils.asNiceString(Utils.unformat(setting.getDescription()), true).replace(",  ", " ")).replace("nBT", "NBT"));
				if (setting instanceof AbstractUniqueSetting<?>) {
					AbstractUniqueSetting<?> unique = (AbstractUniqueSetting<?>) setting;
					if (unique instanceof SettingEnum<?>) {
						List<String> values = Utils.emptyList();
						int i = 0;
						for (Enum<?> value : ((SettingEnum<?>) unique).getTypeClass().getEnumConstants()) {
							if (++i == 15) {
								values.add("...");
								break;
							}
							values.add(value.name());
						}
						if (!compact) lines.add(spaces + "# possible values : " + Utils.asNiceString(values, true));
					}
					lines.add(spaces + unique.getId() + ": '" + (unique.getDef() == null || unique.getDef().isEmpty() ? "/" : unique.getDef()) + "'");
				} else if (setting instanceof AbstractListSetting<?>) {
					AbstractListSetting<?> list = (AbstractListSetting<?>) setting;
					if (list instanceof SettingEnumList<?>) {
						List<String> values = Utils.emptyList();
						int i = 0;
						for (Enum<?> value : ((SettingEnumList<?>) list).getTypeClass().getEnumConstants()) {
							if (++i == 15) {
								values.add("...");
								break;
							}
							values.add(value.name());
						}
						if (!compact) lines.add(spaces + "# possible values : " + Utils.asNiceString(values, true));
					}
					lines.add(spaces + list.getId() + ":" + (list.getDef() != null && !list.getDef().isEmpty() ? "" : " []"));
					if (list.getDef() != null && !list.getDef().isEmpty()) {
						for (String def : list.getDef()) {
							lines.add(spaces + "  - '" + def + "'");
						}
					}
				}
			}
			for (Loadable<?> child : Utils.asSortedList(loadable.getLoadSettings().values())) {
				if (loadable instanceof QObject && Utils.asList("sound", "post_sound", "location").contains(child.getId())) continue;
				if (!compact) lines.add(spaces + "# " + child.getId() + " (" + Utils.separateOnCaps(child.getClass().getSimpleName()) + ", " + (child.loadMandatory() ? "mandatory" : "optional") + ") : " + Utils.uncapitalizeFirstLetter(Utils.asNiceString(Utils.unformat(child.loadDescription()), true).replace(",  ", " ")));
				lines.add(spaces + child.getId() + ":");
				wikiDesc(child, lines, spaces + "  ", compact);
			}
		}
	}

}
