package com.guillaumevdn.questcreator.module;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.Perm;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.placeholder.PlaceholderParser;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.activator.Activator;
import com.guillaumevdn.questcreator.module.activator.ActivatorType;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;
import com.guillaumevdn.questcreator.module.group.Group;
import com.guillaumevdn.questcreator.module.gui.ConfirmGUI;
import com.guillaumevdn.questcreator.module.gui.QClickeableItem;
import com.guillaumevdn.questcreator.module.gui.QClickeableItem.Type;
import com.guillaumevdn.questcreator.module.gui.QGui;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.model.RegModel;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.pool.Pool;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrameType;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.module.quest.QuestManager.PreconditionsCheckResult;
import com.guillaumevdn.questcreator.module.quest.QuestManager.StartOrAwaitResult;
import com.guillaumevdn.questcreator.util.ClickType;

public class ModuleManager {

	// ----------------------------------------------------------------------
	// Fields and constructor
	// ----------------------------------------------------------------------

	private Map<String, QObjectType> questObjectTypes = new HashMap<String, QObjectType>();
	private Map<String, ConditionType> conditionTypes = new HashMap<String, ConditionType>();
	private Map<String, ActivatorType> activatorTypes = new HashMap<String, ActivatorType>();
	private Map<String, TimeFrameType> timeFrameTypes = new HashMap<String, TimeFrameType>();
	private Map<String, Model> models = new HashMap<String, Model>();// LOWER CASE KEY
	private Map<String, Condition> conditions = new HashMap<String, Condition>();// LOWER CASE KEY
	private Map<String, Activator> activators = new HashMap<String, Activator>();// LOWER CASE KEY
	private Map<Class<? extends Activator>, Map<String, Activator>> activatorsByClass = new HashMap<Class<? extends Activator>, Map<String, Activator>>();// LOWER CASE KEY (value map)
	private Map<String, Group> groups = new HashMap<String, Group>();// LOWER CASE KEY
	private Map<String, RegModel> registration = new HashMap<String, RegModel>();// LOWER CASE KEY
	private List<RegModel> sortedRegistration = new ArrayList<RegModel>();
	private Map<String, QGui> guis = new HashMap<String, QGui>();// LOWER CASE KEY
	private Map<String, Pool> pools = new HashMap<String, Pool>();

	public ModuleManager() {
	}

	// get
	/**
	 * Use {@link QObjectType#values()} to get the types
	 * <br/>Use {@link QObjectType#registerType} to register new types
	 */
	@Deprecated
	public Map<String, QObjectType> getQuestObjectTypes() {
		return questObjectTypes;
	}

	/**
	 * Use {@link ConditionType#values()} to get the types
	 * <br/>Use {@link ConditionType#registerType} to register new types
	 */
	@Deprecated
	public Map<String, ConditionType> getConditionTypes() {
		return conditionTypes;
	}

	/**
	 * Use {@link ActivatorType#values()} to get the types
	 * <br/>Use {@link ActivatorType#registerType} to register new types
	 */
	@Deprecated
	public Map<String, ActivatorType> getActivatorTypes() {
		return activatorTypes;
	}

	/**
	 * Use {@link TimeFrameType#values()} to get the types
	 * <br/>Use {@link TimeFrameType#registerType} to register new types
	 */
	@Deprecated
	public Map<String, TimeFrameType> getTimeFrameTypes() {
		return timeFrameTypes;
	}

	public Map<String, Model> getModels() {
		return models;
	}

	public Model getModel(String id) {
		return id == null ? null : models.get(id.toLowerCase());
	}

	public Model getModelByName(String name, Player parser) {
		if (parser == null || name == null) return null;
		name = Utils.unformat(name);
		for (Model model : models.values()) {
			String nm = model.getName(parser);
			if (nm != null && Utils.unformat(nm).equalsIgnoreCase(name)) {
				return model;
			}
		}
		return null;
	}

	public Map<String, Condition> getConditions() {
		return conditions;
	}

	public Condition getCondition(String id) {
		return id == null ? null : conditions.get(id.toLowerCase());
	}

	public Map<String, Activator> getActivators() {
		return activators;
	}

	public Map<Class<? extends Activator>, Map<String, Activator>> getActivatorsByClass() {
		return activatorsByClass;
	}

	public Activator getActivator(String id) {
		return id == null ? null : activators.get(id.toLowerCase());
	}

	public <T extends Activator> Map<String, T> getActivators(Class<T> activatorClass) {
		Map<String, T> result = new HashMap<String, T>();
		if (activatorsByClass.containsKey(activatorClass)) {
			Map<String, Activator> activators = activatorsByClass.get(activatorClass);
			for (String key : activators.keySet()) {
				Activator activator = activators.get(key);
				if (Utils.instanceOf(activator, activatorClass)) {
					result.put(key, (T) activator);
				}
			}
		}
		return result;
	}

	public Map<String, Group> getGroups() {
		return groups;
	}

	public Group getGroup(String id) {
		return id == null ? null : groups.get(id.toLowerCase());
	}

	public Map<String, RegModel> getRegistration() {
		return registration;
	}

	public RegModel getModelRegistration(String id) {
		return id == null ? null : registration.get(id.toLowerCase());
	}

	public List<RegModel> getSortedRegistration() {
		return sortedRegistration;
	}

	public void sortByRegistrationOrder(List<String> modelsIds) {
		if (modelsIds.size() <= 1) return;
		// get all indexes
		final Map<String, Integer> indexes = new HashMap<String, Integer>();
		for (String modelId : modelsIds) {
			RegModel model = getModelRegistration(modelId);
			if (model != null) {
				int index = sortedRegistration.indexOf(model);
				if (index != -1) {
					indexes.put(modelId, index);
				}
			}
		}
		// sort models
		Utils.sortList(modelsIds, new Comparator<String>() {
			@Override
			public int compare(String o1, String o2) {
				Integer i1 = indexes.get(o1.toLowerCase()), i2 = indexes.get(o2.toLowerCase());
				if (i1 == null) return i2 == null ? 0 : -1;
				if (i2 == null) return i1 == null ? 0 : 1;
				return Integer.compare(i1, i2);
			}
		});
	}

	public Map<String, QGui> getGuis() {
		return guis;
	}

	public QGui getGui(String id) {
		return id == null ? null : guis.get(id.toLowerCase());
	}

	public Map<String, Pool> getPools() {
		return pools;
	}

	public Pool getPool(String id) {
		return id != null ? pools.get(id.toLowerCase()) : null;
	}

	// methods
	public void reloadConfig() {
		// clear
		models.clear();
		activators.clear();
		groups.clear();
		models.clear();
		guis.clear();
		// load conditions BEFORE models u idiot #153
		YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/conditions.yml"), "quests/conditions.yml", true, true);
		for (String id : config.getKeysForSection("conditions", false)) {
			ConfigData data = new ConfigData(QuestCreator.inst(), "condition " + id, config, "conditions." + id);
			Condition condition = Condition.load(id, null, data, false, -1, EditorGUI.ICON_CONDITION, null);
			if (condition != null) {
				conditions.put(id.toLowerCase(), condition);
				// log
				if (condition.hasErrors()) {
					QuestCreator.inst().warning("Loaded condition " + id + " but some parts failed to load");
				}
			}
		}
		if (!conditions.isEmpty()) QuestCreator.inst().success("Loaded " + conditions.size() + Utils.getPluralFor(" condition", conditions.size()) + " : " + Utils.asNiceString(conditions.keySet(), true));
		// load models
		loadModels(new File(QuestCreator.inst().getDataFolder() + "/quests/models/"));
		if (!models.isEmpty()) QuestCreator.inst().success("Loaded " + models.size() + Utils.getPluralFor(" model", models.size()) + " : " + Utils.asNiceString(models.keySet(), true));
		// load activators
		config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/activators.yml"), "quests/activators.yml", true, true);
		for (String id : config.getKeysForSection("activators", false)) {
			ConfigData data = new ConfigData(QuestCreator.inst(), "activator " + id, config, "activators." + id);
			Activator activator = Activator.load(id, null, data, false, -1, EditorGUI.ICON_TECHNICAL, null);
			if (activator != null) {
				activators.put(id.toLowerCase(), activator);
				Map<String, Activator> byClass = activatorsByClass.get(activator.getClass());
				if (byClass == null) activatorsByClass.put(activator.getClass(), byClass = new HashMap<String, Activator>());
				byClass.put(id.toLowerCase(), activator);
				// log
				if (activator.hasErrors()) {
					QuestCreator.inst().warning("Loaded quest activator " + id + " but some parts failed to load");
				}
			}
		}
		if (!activators.isEmpty()) QuestCreator.inst().success("Loaded " + activators.size() + Utils.getPluralFor(" activator", activators.size()) + " : " + Utils.asNiceString(activators.keySet(), true));
		// load groups
		config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/groups.yml"), "quests/groups.yml", true, true);
		for (String id : config.getKeysForSection("groups", false)) {
			ConfigData data = new ConfigData(QuestCreator.inst(), "group " + id, config, "groups." + id);
			Group group = new Group(id, null, false, -1, EditorGUI.ICON_GROUP, null);
			group.load(data);
			groups.put(id.toLowerCase(), group);
			// log
			if (group.hasErrors()) {
				QuestCreator.inst().warning("Loaded quest group " + id + " but some parts failed to load");
			}
		}
		if (!groups.isEmpty()) QuestCreator.inst().success("Loaded " + groups.size() + Utils.getPluralFor(" group", groups.size()) + " : " + Utils.asNiceString(groups.keySet(), true));
		// load registration
		loadRegistration();
		// load guis
		loadGuis(new File(QuestCreator.inst().getDataFolder() + "/guis/"));
		if (!guis.isEmpty()) QuestCreator.inst().success("Loaded " + guis.size() + Utils.getPluralFor(" GUI", guis.size()) + " : " + Utils.asNiceString(guis.keySet(), true));
		// load pools
		config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/pools.yml"), "quests/pools.yml", true, true);
		for (String id : config.getKeysForSection("pools", false)) {
			ConfigData data = new ConfigData(QuestCreator.inst(), "pool " + id, config, "pools." + id);
			Pool pool = new Pool(id, null, false, -1, EditorGUI.ICON_TECHNICAL, null);
			pool.load(data);
			pools.put(id.toLowerCase(), pool);
			// log
			if (pool.hasErrors()) {
				QuestCreator.inst().warning("Loaded quest pool " + id + " but some parts failed to load");
			}
		}
		if (!pools.isEmpty()) QuestCreator.inst().success("Loaded " + pools.size() + Utils.getPluralFor(" quest pool", pools.size()) + " : " + Utils.asNiceString(pools.keySet(), true));
	}

	public void loadRegistration() {
		registration.clear();
		sortedRegistration.clear();
		YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/registration.yml"), "quests/registration.yml", true, true);
		for (String id : config.getKeysForSection("quests", false)) {
			ConfigData data = new ConfigData(QuestCreator.inst(), "quest registration " + id, config, "quests." + id);
			RegModel regModel = new RegModel(id, null, false, -1, EditorGUI.ICON_QUEST, null);
			regModel.load(data);
			registration.put(id.toLowerCase(), regModel);
			sortedRegistration.add(regModel);
			// log
			if (regModel.hasErrors()) {
				QuestCreator.inst().warning("Loaded quest model registration " + id + " but some parts failed to load");
			}
		}
		if (!registration.isEmpty()) QuestCreator.inst().success("Loaded " + registration.size() + Utils.getPluralFor(" model", registration.size()) + " registration : " + Utils.asNiceString(registration.keySet(), true));
	}

	public void loadModels(File file) {
		if (file == null) return;
		// directory
		if (file.isDirectory()) {
			for (File f : file.listFiles()) {
				loadModels(f);
			}
		}
		// quest file
		else {
			if (file.exists() && file.isFile() && file.getName().toLowerCase().endsWith(".yml")) {
				try {
					// get id and config
					String id = Utils.getFileNameWithoutExtension(file).toLowerCase();
					YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), file, null, false, true);
					// load
					Model model = new Model(id, file, null, false, -1, EditorGUI.ICON_QUEST, null);
					ConfigData data = new ConfigData(QuestCreator.inst(), "quest model " + id, config, "");
					model.load(data);
					models.put(id, model);
					// log
					if (model.hasErrors()) {
						QuestCreator.inst().warning("Loaded quest model " + id + " but some parts failed to load");
					}
				} catch (Throwable exception) {
					QuestCreator.inst().error("Could not load quest model from file " + file.getPath() + " :");
					exception.printStackTrace();
				}
			}
		}
	}

	public void loadGuis(File file) {
		if (file == null) return;
		// directory
		if (file.isDirectory()) {
			for (File f : file.listFiles()) {
				loadGuis(f);
			}
		}
		// gui file
		else {
			if (file.exists() && file.isFile() && file.getName().toLowerCase().endsWith(".yml")) {
				try {
					// get id and config
					String id = Utils.getFileNameWithoutExtension(file).toLowerCase();
					YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), file, null, false, true);
					// load
					QGui gui = new QGui(id, file, null, false, -1, EditorGUI.ICON_ITEM, null);
					ConfigData data = new ConfigData(QuestCreator.inst(), "gui " + id, config, "");
					gui.load(data);
					guis.put(id, gui);
					// log
					if (gui.hasErrors()) {
						QuestCreator.inst().warning("Loaded gui " + id + " but some parts failed to load");
					}
				} catch (Throwable exception) {
					QuestCreator.inst().error("Could not load gui from file " + file.getPath() + " :");
					exception.printStackTrace();
				}
			}
		}
	}

	// notify errors for models and categories
	private List<String> exampleQuests = Utils.asList("example", "example_farm_1", "example_farm_2");
	public void notifyLoadingErrors(Player player) {
		// find errors
		List<String> activatorLoadingError = Utils.emptyList();
		List<String> groupLoadingError = Utils.emptyList();
		List<String> questLoadingError = Utils.emptyList();
		List<String> questRegistrationUnknown = Utils.emptyList();
		List<String> questActivatorUnknown = Utils.emptyList();
		for (Activator activator : getActivators().values()) {
			if (activator.hasErrors()) activatorLoadingError.add(activator.getId());
		}
		for (Group group : getGroups().values()) {
			if (group.hasErrors()) groupLoadingError.add(group.getId());
		}
		for (Model model : models.values()) {
			if (exampleQuests.contains(model.getId())) continue;
			if (model.hasErrors()) questLoadingError.add(model.getId());
			RegModel reg = getModelRegistration(model.getId());
			if (reg == null) questRegistrationUnknown.add(model.getId());
			else if (reg.getActivators().getValue() == null || reg.getActivators().getValue().isEmpty()) questActivatorUnknown.add(model.getId());
		}
		// log
		if (activatorLoadingError.isEmpty() && groupLoadingError.isEmpty() && questLoadingError.isEmpty() && questRegistrationUnknown.isEmpty() && questActivatorUnknown.isEmpty()) return;
		QuestCreator.inst().messageError(player, "Some problems were found on loading :");
		if (!activatorLoadingError.isEmpty()) QuestCreator.inst().messageError(player, "- Error while loading activator" + Utils.getPlural(activatorLoadingError.size()) + " : <" + Utils.asNiceString(activatorLoadingError, true) + ">");
		if (!groupLoadingError.isEmpty()) QuestCreator.inst().messageError(player, "- Error while loading group" + Utils.getPlural(groupLoadingError.size()) + " : <" + Utils.asNiceString(groupLoadingError, true) + ">");
		if (!questLoadingError.isEmpty()) QuestCreator.inst().messageError(player, "- Error while loading quest model" + Utils.getPlural(questLoadingError.size()) + " : <" + Utils.asNiceString(questLoadingError, true) + ">");
		if (!questRegistrationUnknown.isEmpty()) QuestCreator.inst().messageError(player, "- Unregistered quest model" + Utils.getPlural(questRegistrationUnknown.size()) + " : <" + Utils.asNiceString(questRegistrationUnknown, true) + ">");
		if (!questActivatorUnknown.isEmpty()) QuestCreator.inst().messageError(player, "- Empty activators for quest model" + Utils.getPlural(questActivatorUnknown.size()) + " : <" + Utils.asNiceString(questActivatorUnknown, true) + ">");
		QuestCreator.inst().messageError(player, "... the above objects won't work as intended.");
	}

	// gui
	public QClickeableItem getGUIQuestItem(final Player parser, final QCUser user, final List<Quest> userQuests, final StartCause startCause, final Model model, final int slot, final ClickType clickTypeInfo, final ClickType clickTypeStart, final ClickType clickTypeStop, final boolean showQuestAvailable, final boolean showQuestProgress, final boolean showQuestCooldown, final boolean showQuestCompleted, final boolean showQuestUnavailable) {
		// in progress
		final Quest quest = QuestCreator.inst().getData().getQuests().getElement(user.getInfo(), model.getId());
		if (quest != null) {
			if (!showQuestProgress) return null;
			ItemData item = model.getItemProgress().getParsedValue(parser);
			ItemData it = item == null ? null : model.validateItem(parser, new ItemData("quest_progress_" + quest.getModel().getId(), slot, item.getItemStack("{name}", model.getName(parser), "{description}", model.getDescription(parser), "{detailed_progression}", quest.getDetailedProgression(false, false))), QCPerm.QUESTCREATOR_GUI_SEE_PROGRESS);
			if (it != null && !quest.getLeader().equals(user.getInfo())) {
				List<String> lore = it.getLore() == null ? Utils.emptyList() : it.getLore();
				lore.addAll(QCLocale.MISC_QUESTCREATOR_COOPQUESTDESC.getLines("{leader}", quest.getLeader().toOfflinePlayer().getName()));
				it.setLore(lore);
			}
			return it == null ? null : new QClickeableItem(parser, model, Type.QUEST_PROGRESS, it) {
				@Override
				public void onClick(final Player player, org.bukkit.event.inventory.ClickType clickType, final GUI gui, int pageIndex) {
					if (clickTypeInfo != null && ((clickTypeInfo.equals(ClickType.RIGHT_CLICK) && clickType.isRightClick()) || (clickTypeInfo.equals(ClickType.LEFT_CLICK) && clickType.isLeftClick()))) {
						QCLocale.MSG_QUESTCREATOR_QUESTINFO.send(player, "{name}", model.getName(parser), "{description}", model.getDescription(parser));
					} else if (clickTypeStop != null && ((clickTypeStop.equals(ClickType.RIGHT_CLICK) && clickType.isRightClick()) || (clickTypeStop.equals(ClickType.LEFT_CLICK) && clickType.isLeftClick()))) {
						if (!quest.getState().equals(QuestState.RUNNING)) {// not running
							QuestCreator.inst().error("Couldn't stop quest " + model.getId() + " for " + player.getName() + " (leader " + quest.getLeader().toStringName() + ") because it's not active");
						} else {
							// leader of the quest
							if (quest.getLeader().equals(user.getInfo())) {
								if (!QCPerm.QUESTCREATOR_GUI_STOP.has(player)) {// no permission
									GLocale.MSG_GENERIC_NOPERMISSION.send(player, "{plugin}", QuestCreator.inst().getName());
								} else if (QCPerm.QUESTCREATOR_ADMIN.has(player) ? false : (!quest.isUser(new UserInfo(player)) ? true : !quest.getModel().getAllowStop(parser))) {// can't stop
									QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(player, "{quest}", quest.getModel().getName(parser));
								} else {// cancel
									new ConfirmGUI("item_confirm_cancelquest", "{quest}", quest.getModel().getName(player)) {
										@Override
										protected void onConfirm() {
											quest.stop(StopCause.GUI_CANCEL, false, false, true);
											gui.open(player);
										}
										@Override
										protected void onCancel() {
											gui.open(player);
										}
									}.openOrConfirm(player, "enabled_for_quest_cancel");
								}
							}
							// coop quest
							else {
								if (!QCPerm.QUESTCREATOR_GUI_QUITCOOP.has(player)) {// no permission
									GLocale.MSG_GENERIC_NOPERMISSION.send(player, "{plugin}", QuestCreator.inst().getName());
								} else {
									int allowUntilCoop = quest.getModel().getAllowCoopLeaveUntilRemainingCoop(quest.getLeader().toPlayer());
									if (quest.getCoopUsers().size() - 1 < allowUntilCoop) {
										QCLocale.MSG_QUESTCREATOR_CANTLEAVECOOPQUEST.send(player, "{quest}", quest.getModel().getName(parser));
									} else {// quit
										new ConfirmGUI("item_confirm_quitcoopquest", "{quest}", quest.getModel().getName(player)) {
											@Override
											protected void onConfirm() {
												// leave user
												quest.removeCoopUser(user.getInfo());
												// apply cooldown eventually
												Player leader = quest.getLeader().toPlayer();
												QCUser playerUser = QCUser.get(player);
												if (playerUser != null && quest.getModel().getCooldownIfLeave(leader)) {
													Cooldown cooldown = model.getCooldown(leader);
													if (cooldown != null && cooldown.getType().toString().contains("ENABLED")) {
														try {
															long cooldownMillis = Utils.getMinutesInMillis(Integer.parseInt(PlaceholderParser.parseAll(leader, cooldown.getSetting())));
															if (cooldownMillis > 0L) {
																playerUser.setCooldownEnd(model.getId(), System.currentTimeMillis() + cooldownMillis, true);
															}
														} catch (Throwable exception) {
															exception.printStackTrace();
															QuestCreator.inst().error("Can't parse cooldown " + cooldown.getSetting() + " for quest " + model.getId() + " (leader " + leader.getName() + ")");
														}
													}
												}
												// reopen GUI
												gui.open(player);
											}
											@Override
											protected void onCancel() {
												gui.open(player);
											}
										}.openOrConfirm(player, "enabled_for_quest_quitcoop");
									}
								}
							}
						}
					}
				}
			};
		} else {
			// completed
			int completions = user.getQuestHistorySize(model.getId());
			int max = model.getMaxCompletions(parser);
			if (max > 0 && completions >= max) {
				return !showQuestCompleted ? null : getGUIQuestItemRegular(parser, model, Type.QUEST_COMPLETED, "quest_completed_" + model.getId(), clickTypeInfo, slot, model.getItemCompleted().getParsedValue(parser), QCPerm.QUESTCREATOR_GUI_SEE_COMPLETED, "{name}", model.getName(parser), "{description}", model.getDescription(parser), "{completions}", "" + completions, "{completed}", "" + completions, "{plural}", (completions > 1 ? "s" : ""));
			}
			// cooldown
			else if (!user.isCooldownOver(model.getId())) {
				return !showQuestCooldown ? null : getGUIQuestItemRegular(parser, model, Type.QUEST_COOLDOWN, "quest_cooldown_" + model.getId(), clickTypeInfo, slot, model.getItemCooldown().getParsedValue(parser), QCPerm.QUESTCREATOR_GUI_SEE_COOLDOWN, "{name}", model.getName(parser), "{description}", model.getDescription(parser), "{completions}", "" + completions, "{completed}", "" + completions, "{plural}", Utils.getPlural(completions), "{cooldown}", Utils.formatDurationMillis(user.getRemainingCooldown(model.getId())));
			}
			// cooldown (pool)
			else if (!model.isPoolValid(user, parser)) {
				return !showQuestCooldown ? null : getGUIQuestItemRegular(parser, model, Type.QUEST_COOLDOWN, "quest_cooldown_" + model.getId(), clickTypeInfo, slot, model.getItemCooldownPool().getParsedValue(parser), QCPerm.QUESTCREATOR_GUI_SEE_COOLDOWN, "{name}", model.getName(parser), "{description}", model.getDescription(parser), "{completions}", "" + completions, "{completed}", "" + completions, "{plural}", Utils.getPlural(completions), "{cooldown}", Utils.formatDurationMillis(model.getPoolRemainingCooldown(user, parser)));
			}
			// available or unavailable
			else {
				// unavailable (group)
				RegModel reg = QuestCreator.inst().getModuleManager().getModelRegistration(model.getId());
				Group group = reg != null ? QuestCreator.inst().getModuleManager().getGroup(reg.getGroup(parser)) : null;
				List<String> detailedErrors = null;
				if (group != null) {
					List<String> groupQuests = group.getQuests(parser);
					// max concurrent reached
					int curr = 0;
					for (Quest qu : userQuests) {
						if (groupQuests.contains(qu.getModel().getId())) {
							++curr;
						}
					}
					int maxConcurrent = group.getMaxConcurrent(parser);
					if (maxConcurrent > 0 && curr > maxConcurrent) {
						detailedErrors = model.getStartConditionsErrors(parser, new ArrayList<Player>());
					}
					// previous quest not done
					else if (group.getExecutionOrder(parser)) {
						int index = groupQuests.indexOf(model.getId());
						if (index == -1 || (index > 0 && user.getQuestHistorySize(groupQuests.get(index - 1)) == 0)) {
							detailedErrors = QCLocale.MSG_QUESTCREATOR_PREVIOUSNOTCOMPLETED.getLines();
						}
					}
				}
				// unavailable (preconditions)
				if (QuestCreator.inst().getQuestManager().preconditionsCheck(model, parser, Utils.asList(parser), false, false, false, false, true, true, true, true, true, true, true, true, true, true, true, true, true).equals(PreconditionsCheckResult.INVALID)) {
					detailedErrors = model.getStartConditionsErrors(parser, new ArrayList<Player>());
				}
				// unavailable
				if (detailedErrors != null) {
					return !showQuestUnavailable ? null : getGUIQuestItemRegular(parser, model, Type.QUEST_UNAVAILABLE, "quest_unavailable_" + model.getId(), clickTypeInfo, slot, model.getItemUnavailable().getParsedValue(parser), QCPerm.QUESTCREATOR_GUI_SEE_UNAVAILABLE, "{name}", model.getName(parser), "{description}", model.getDescription(parser), "{detailed_errors}", detailedErrors);
				}
				// available
				else {
					if (!showQuestAvailable) return null;
					ItemData item = model.getItemAvailable().getParsedValue(parser);
					ItemData it = item == null ? null : model.validateItem(parser, new ItemData("quest_available_" + model.getId(), slot, item.getItemStack("{name}", model.getName(parser), "{description}", model.getDescription(parser), "{completions}", "" + completions, "{completed}", "" + completions, "{plural}", (completions > 1 ? "s" : ""))), QCPerm.QUESTCREATOR_GUI_SEE_AVAILABLE);
					return it == null ? null : new QClickeableItem(parser, model, Type.QUEST_AVAILABLE, it) {
						@Override
						public void onClick(final Player player, org.bukkit.event.inventory.ClickType clickType, final GUI gui, int pageIndex) {
							if (clickTypeInfo != null && ((clickTypeInfo.equals(ClickType.RIGHT_CLICK) && clickType.isRightClick()) || (clickTypeInfo.equals(ClickType.LEFT_CLICK) && clickType.isLeftClick()))) {
								QCLocale.MSG_QUESTCREATOR_QUESTINFO.send(player, "{name}", model.getName(parser), "{description}", model.getDescription(parser));
							} else if (clickTypeStart != null && ((clickTypeStart.equals(ClickType.RIGHT_CLICK) && clickType.isRightClick()) || (clickTypeStart.equals(ClickType.LEFT_CLICK) && clickType.isLeftClick()))) {
								Quest quest = QuestCreator.inst().getData().getQuests().getElement(new UserInfo(parser), model.getId());
								if (quest != null) {// running
									QuestCreator.inst().error("Couldn't start quest " + model.getId() + " for " + player.getName() + " because it's already active");
								} else if (!QCPerm.QUESTCREATOR_GUI_START.has(parser)) {// no permission
								} else {// start attempt
									new ConfirmGUI("item_confirm_startquest", "{quest}", model.getName(player)) {
										@Override
										protected void onConfirm() {
											if (QuestCreator.inst().getQuestManager().startOrAwait(model, startCause, player, Utils.asList(player), false, false, true, true, true, true, true, true, true, true, true, true, true, true, true, true, true).equals(StartOrAwaitResult.STARTED)) {
												if (QuestCreator.inst().getConfiguration().getBoolean("gui.confirm_gui.close_gui_after_quest_start", false)) {
													player.closeInventory();
												} else {
													gui.open(player);
												}
											}
										}
										@Override
										protected void onCancel() {
											gui.open(player);
										}
									}.openOrConfirm(player, "enabled_for_quest_start");
								}
							}
						}
					};
				}
			}
		}
	}

	private QClickeableItem getGUIQuestItemRegular(final Player parser, final Model model, final Type type, final String itemId, final ClickType clickTypeInfo, int slot, ItemData modelItem, Perm perm, Object... placeholders) {
		ItemData item = model.validateItem(parser, modelItem, perm);
		if (item == null) return null;
		return new QClickeableItem(parser, model, type, new ItemData(itemId, slot, item.getItemStack(placeholders))) {
			@Override
			public void onClick(Player player, org.bukkit.event.inventory.ClickType clickType, GUI gui, int pageIndex) {
				if (clickTypeInfo != null && ((clickTypeInfo.equals(ClickType.RIGHT_CLICK) && clickType.isRightClick()) || (clickTypeInfo.equals(ClickType.LEFT_CLICK) && clickType.isLeftClick()))) {
					QCLocale.MSG_QUESTCREATOR_QUESTINFO.send(player, "{name}", model.getName(parser), "{description}", model.getDescription(parser));
				}
			}
		};
	}

}
