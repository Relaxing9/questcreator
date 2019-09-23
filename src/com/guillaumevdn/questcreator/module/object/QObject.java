package com.guillaumevdn.questcreator.module.object;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.ParseableContainment;
import com.guillaumevdn.gcore.lib.parseable.container.CPSound;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorItem;
import com.guillaumevdn.gcore.lib.parseable.editor.ModifCallback;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnumList;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPText;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.ForbiddenActionType;
import com.guillaumevdn.questcreator.module.Goto;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.parseable.container.CPConditions;
import com.guillaumevdn.questcreator.util.parseable.container.CPConditions.TakeContext;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;
import com.guillaumevdn.questcreator.util.parseable.primitive.PPGoto;

/**
 * Represents the configuration and data of a quest object
 */
public abstract class QObject extends ContainerParseable {

	// base
	private QObjectType type;
	private CPLocation location;
	public int SETTINGS_SLOT_START = 1;

	private PPEnum<QuestUserRole> onlyForRole = addComponent(new PPEnum<QuestUserRole>("only_for_role", this, null, QuestUserRole.class, "quest user role", false, 9, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ONLYFORROLELORE.getLines()));
	private PPEnumList<ForbiddenActionType> forbidden = addComponent(new PPEnumList<ForbiddenActionType>("forbidden", this, Utils.emptyList(), ForbiddenActionType.class, "forbidden action", false, 10, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_FORBIDDENLORE.getLines()));
	private CPConditions progressConditions = addComponent(new CPConditions("progress_conditions", this, true, false, 11, EditorGUI.ICON_CONDITION, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSCONDITIONSLORE.getLines()));

	private PPInteger wait = addComponent(new PPInteger("wait", this, "0", 0, Integer.MAX_VALUE, false, 18, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_WAITINGTIMELORE.getLines()));
	private PPInteger timeLimit = addComponent(new PPInteger("time_limit", this, "0", -1, Integer.MAX_VALUE, false, 19, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITLORE.getLines()));
	private PPString timeLimitReminderActionbar = addComponent(new PPString("time_limit_reminder_actionbar", this, null, false, 20, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITACTIONBARLORE.getLines()));
	private PPString timeLimitReminderBossbar = addComponent(new PPString("time_limit_reminder_bossbar", this, null, false, 21, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITBOSSBARLORE.getLines()));
	private PPString timeLimitReminderTitle = addComponent(new PPString("time_limit_reminder_title", this, null, false, 22, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITTITLELORE.getLines()));
	private PPString timeLimitReminderChat = addComponent(new PPString("time_limit_reminder_chat", this, null, false, 23, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITCHATLORE.getLines()));
	private PPInteger chance = addComponent(new PPInteger("chance", this, "100", 0, 100, false, 24, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHANCELORE.getLines()));// TODO : make this a double
	private PPInteger progressChance = addComponent(new PPInteger("progress_chance", this, "100", 0, 100, false, 25, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSCHANCELORE.getLines()));// TODO : make this a double
	private PPBoolean progressChanceFailCancelEvent = addComponent(new PPBoolean("progress_chance_fail_cancel_event", this, "false", false, 26, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSCHANCEFAILCANCELEVENTLORE.getLines()));

	private PPGoto goto_ = addComponent(new PPGoto("goto", this, null, false, 27, EditorGUI.ICON_GOTO, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOLORE.getLines()));
	private PPStringList gotoStartBranches = addComponent(new PPStringList("goto_start_branches", this, null, false, 28, EditorGUI.ICON_GOTO, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOSTARTBRANCHESLORE.getLines()));
	private PPStringList gotoStartIndividualBranches = addComponent(new PPStringList("goto_start_individual_branches", this, null, false, 29, EditorGUI.ICON_GOTO, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOSTARTINDIVIDUALBRANCHESLORE.getLines()));
	private PPGoto timeLimitFailGoto = addComponent(new PPGoto("time_limit_fail_goto", this, null, false, 30, EditorGUI.ICON_GOTO, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TIMELIMITFAILGOTOLORE.getLines()));

	private PPString name = addComponent(new PPString("name", this, null, false, 36, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NAMELORE.getLines()));
	private PPString progressName = addComponent(new PPString("progress_name", this, null, false, 37, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSNAMELORE.getLines()));
	private PPText message = addComponent(new PPText("message", this, null, false, 38, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MESSAGELORE.getLines()));
	private PPText postMessage = addComponent(new PPText("post_message", this, null, false, 39, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_POSTMESSAGELORE.getLines()));
	private CPSound sound = addComponent(new CPSound("sound", this, false, 40, EditorGUI.ICON_SOUND, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SOUNDLORE.getLines()));
	private CPSound postSound = addComponent(new CPSound("post_sound", this, false, 41, EditorGUI.ICON_SOUND, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_POSTSOUNDLORE.getLines()));
	private PPBoolean hideChat = addComponent(new PPBoolean("hide_chat", this, "false", false, 42, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_HIDECHATLORE.getLines()));

	public QObject(String id, QObjectType type, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "quest object", mandatory, editorSlot, editorIcon, editorDescription);
		this.type = type;
		this.location = !type.getLocationNeed().equals(CPLocation.Need.USELESS) ? addComponent(new CPLocation("location", this, type.getLocationNeed().equals(CPLocation.Need.REQUIRED), 17, EditorGUI.ICON_LOCATION, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_LOCATIONLORE.getLines())) : null;
	}

	// get
	public QObjectType getType() {
		return type;
	}

	public PPString getName() {
		return name;
	}

	public String getName(Player parser) {
		return name.getParsedValue(parser);
	}

	public PPString getProgressName() {
		return progressName;
	}

	public String getProgressName(Player parser) {
		return progressName.getParsedValue(parser);
	}

	public PPGoto getGoto() {
		return goto_;
	}

	public Goto getGoto(Player parser) {
		return goto_.getParsedValue(parser);
	}

	public PPStringList getGotoStartBranches() {
		return gotoStartBranches;
	}

	public List<String> getGotoStartBranches(Player parser) {
		return gotoStartBranches == null ? null : gotoStartBranches.getParsedValue(parser);
	}

	public PPStringList getGotoStartIndividualBranches() {
		return gotoStartIndividualBranches;
	}

	public List<String> getGotoStartIndividualBranches(Player parser) {
		return gotoStartIndividualBranches == null ? null : gotoStartIndividualBranches.getParsedValue(parser);
	}

	public PPText getMessage() {
		return message;
	}

	public Text getMessage(Player parser) {
		return message.getParsedValue(parser);
	}

	public PPText getPostMessage() {
		return postMessage;
	}

	public Text getPostMessage(Player parser) {
		return postMessage.getParsedValue(parser);
	}

	public PPInteger getWait() {
		return wait;
	}

	public Integer getWait(Player parser) {
		return wait.getParsedValue(parser);
	}

	public PPInteger getChance() {
		return chance;
	}

	public Integer getChance(Player parser) {
		return chance.getParsedValue(parser);
	}

	public PPInteger getProgressChance() {
		return progressChance;
	}

	public Integer getProgressChance(Player parser) {
		return progressChance.getParsedValue(parser);
	}

	public PPBoolean getProgressChanceFailCancelEvent() {
		return progressChanceFailCancelEvent;
	}

	public Boolean getProgressChanceFailCancelEvent(Player parser) {
		return progressChanceFailCancelEvent.getParsedValue(parser);
	}

	public CPConditions getProgressConditions() {
		return progressConditions;
	}

	public PPEnumList<ForbiddenActionType> getForbidden() {
		return forbidden;
	}

	public List<ForbiddenActionType> getForbidden(Player parser) {
		return forbidden.getParsedValue(parser);
	}

	public CPSound getSound() {
		return sound;
	}

	public CPSound getPostSound() {
		return postSound;
	}

	public CPLocation getLocation() {
		return location;
	}

	public PPEnum<QuestUserRole> getOnlyForRole() {
		return onlyForRole;
	}

	public QuestUserRole getOnlyForRole(Player parser) {
		return onlyForRole.getParsedValue(parser);
	}

	public PPInteger getTimeLimit() {
		return timeLimit;
	}

	public Integer getTimeLimit(Player parser) {
		return timeLimit.getParsedValue(parser);
	}

	public PPGoto getTimeLimitFailGoto() {
		return timeLimitFailGoto;
	}

	public Goto getTimeLimitFailGoto(Player parser) {
		return timeLimitFailGoto.getParsedValue(parser);
	}

	public PPString getTimeLimitReminderActionbar() {
		return timeLimitReminderActionbar;
	}

	public String getTimeLimitReminderActionbar(Player parser) {
		return timeLimitReminderActionbar.getParsedValue(parser);
	}

	public PPString getTimeLimitReminderBossbar() {
		return timeLimitReminderBossbar;
	}

	public String getTimeLimitReminderBossbar(Player parser) {
		return timeLimitReminderBossbar.getParsedValue(parser);
	}

	public PPString getTimeLimitReminderTitle() {
		return timeLimitReminderTitle;
	}

	public String getTimeLimitReminderTitle(Player parser) {
		return timeLimitReminderTitle.getParsedValue(parser);
	}

	public PPString getTimeLimitReminderChat() {
		return timeLimitReminderChat;
	}

	public String getTimeLimitReminderChat(Player parser) {
		return timeLimitReminderChat.getParsedValue(parser);
	}

	public PPBoolean getHideChat() {
		return hideChat;
	}

	public Boolean getHideChat(Player parser) {
		return hideChat.getParsedValue(parser);
	}

	// clone
	protected QObject() {
		super();
	}

	@Override
	public QObject clone() {
		QObject clone = (QObject) super.clone();
		clone.type = type;
		return clone;
	}

	@Override
	public <T extends Parseable> T cloneAs(Class<T> clazz) {
		QObject clone = (QObject) super.cloneAs(clazz);
		clone.type = type;
		return (T) clone;
	}

	// methods
	public void preMessageSound(Quest quest) {
		Player leader = quest.getLeader().toPlayer();
		if (leader == null) return;
		List<Player> players = UserInfo.getOnlinePlayers(quest.getUsers());
		// message
		Text message = getMessage(leader);
		if (message != null) {
			message.send(players, quest.getMessageReplacers(true, true));
		}
		// sound
		getSound().play(players, leader);
	}

	public void postMessageSound(Quest quest) {
		Player leader = quest.getLeader().toPlayer();
		if (leader == null) return;
		List<Player> players = UserInfo.getOnlinePlayers(quest.getUsers());
		// message
		Text postMessage = getPostMessage(leader);
		if (postMessage != null) {
			postMessage.send(players, quest.getMessageReplacers(true, true));
		}
		// sound
		getPostSound().play(players, leader);
	}

	public ProgressConditionsCheckResult checkAndTakeProgressConditions(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
		// success
		Goto failGoto = getProgressConditions().getGotoIfNotValid(quest.getLeader().toPlayer());
		if (getProgressConditions().isValid(quest, failGoto != null && !failGoto.getType().equals(Goto.Type.NONE))) {
			// take and complete
			getProgressConditions().take(quest, TakeContext.AFTER_COMPLETION);
			return ProgressConditionsCheckResult.CAN_PROGRESS;
		}
		// fail
		else {
			// has fail goto
			if (failGoto != null && !failGoto.getType().equals(Goto.Type.NONE)) {
				activeBranch.getActiveObject().setCustomGoto(failGoto);
				progress.setCurrent(progress.getGoal());
				return ProgressConditionsCheckResult.CANT_PROGRESS_GOTO;
			}
			// no fail goto, so just wait until the conditions are completed
			return ProgressConditionsCheckResult.CANT_PROGRESS;
		}
	}

	public static enum ProgressConditionsCheckResult {
		CAN_PROGRESS,
		CANT_PROGRESS,
		CANT_PROGRESS_GOTO;
	}

	/**
	 * Initializes the object (load settings such as NPC or location instances) and set the progress goal and progress. Goal should at least be 1 in every case.
	 * @param quest the quest
	 * @param progress a new progression object initialized with current progress set to 0 and goal set to 1.
	 */
	public abstract void initialize(Quest quest, ActiveBranch branch, ObjectProgression progress);

	/**
	 * Either check if the player has made any progress (if this is a player object) or perform an action (if this is a server object). This should not be called on special objects such as GROUP, NO_ACTION or DIVERGE.
	 * <br/>This method is called every second or when a corresponding type event is fired ONLY IF the progress is not completed already
	 * <br/>Don't forget to increment the progress AND to return the correct result.
	 * @param quest the quest
	 * @param progress the current progression for this object
	 * @param rawEvent the event, null if it was a timer call
	 * @param player the player, null if it was a timer call
	 * @param playerChecks true if we should check if the player is in the quest, and if he has the correct role
	 * @return a result depending on the quest object type and actions performed
	 */
	public abstract BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, Event rawEvent, Player player, boolean playerChecks);

	// log error
	private static long nextErrorLog = 0L;

	protected static void logError(String message) {
		if (nextErrorLog > System.currentTimeMillis()) return;
		nextErrorLog = System.currentTimeMillis() + 5000L;
		QuestCreator.inst().error(message);
	}

	// save
	@Override
	public void save(ConfigData data) {
		super.save(data);
		if (data != null) {
			data.getConfig().set(data.getPath() + ".type", type.getId());
		}
	}

	// editor
	@Override
	public List<String> describe(int depth) {
		List<String> desc = super.describe(depth);
		String spaces = Utils.copyString(" ", depth + 1);
		desc.add(1, spaces + " §6> type : §e" + type.getId());
		return desc;
	}

	@Override
	protected void fillEditor(final EditorGUI gui, Player player, final ModifCallback onModif) {
		// add type selector
		gui.setRegularItem(new EditorItem("object_type", 0, EditorGUI.ICON_OBJECT, "§6type", QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TYPELORE.getLines()) {
			@Override
			protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
				// create sub GUI
				String name = Utils.getNewInventoryName(gui.getName(), "type");
				EditorGUI sub = new EditorGUI(getLastData().getPlugin(), gui, name, 9, GUI.SLOTS_0_TO_7) {
					private EditorGUI subThis = this;
					@Override
					protected void fill() {
						// current
						EditorGUI.fillItemCurrent(subThis, player, "type", Utils.asList(type.getId()), null, "quest object type", isMandatory(), getEditorIcon(), 0, onModif);
						// select
						setRegularItem(new EditorItem("control_item_select", 2, Mat.ENDER_CHEST, GLocale.GUI_GENERIC_EDITORENUMSELECT.getLine(), GLocale.GUI_GENERIC_EDITORENUMSELECTLORE.getLines()) {
							@Override
							protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
								// selection gui
								EditorGUI subSelection = new EditorGUI(getLastData().getPlugin(), gui, Utils.getNewInventoryName(gui.getName(), "Select"), 54, GUI.SLOTS_0_TO_44) {
									@Override
									protected void fill() {
										// add values
										for (final QObjectType val : Utils.asSortedList(QObjectType.values(), Utils.objectSorter)) {
											final String valName = val.getId();
											setRegularItem(new EditorItem("value_" + valName, -1, Mat.ENDER_CHEST, "§6" + valName, null) {
												@Override
												protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
													QObject curr = QObject.this;
													final QObject result = val.createNew(curr.getId(), curr.getParent(), curr.getLastData().clone(), false, curr.isMandatory(), curr.getEditorSlot(), curr.getEditorIcon(), curr.getEditorDescription(), false);
													// error loading
													if (result == null) {
														player.sendMessage("§cAn unknown error occured, check the console for more details.");
														gui.open(player);
													}
													// success
													else {
														// replace result
														if (Utils.instanceOf(QObject.this.getParent(), ParseableContainment.class)) {
															((ParseableContainment<QObject>) QObject.this.getParent()).replaceContaining(result);
														}
														onModif.callback(result, subThis, player);
														// create result GUI
														String name = Utils.getNewInventoryName(gui.getName(), result.getId());
														EditorGUI comp = new EditorGUI(result.getLastData().getPlugin(), gui.getParent(), name, result.getEditorSize(), result.getEditorRegularSlots()) {
															private EditorGUI compThis = this;
															@Override
															protected void fill() {
																result.fillEditor(compThis, player, onModif);
																// back item (do it there after filling the other GUI because otherwise it doesn't appear somehow)
																compThis.setPersistentItem(new EditorItem("control_item_back", result.getEditorBackSlot(), Mat.ARROW, GLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
																	@Override
																	protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
																		gui.getParent().open(player);
																	}
																});
															}
														};
														// open it
														comp.open(player);
													}
												}
											});
										}
										// back item
										setPersistentItem(new EditorItem("control_item_back", 52, Mat.ARROW, GLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
											@Override
											protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
												gui.open(player);
											}
										});
									}
								};
								// open it
								subSelection.open(player);
							}
						});
						// back item
						setPersistentItem(new EditorItem("control_item_back", 8, Mat.ARROW, GLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
							@Override
							protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
								gui.open(player);
							}
						});
					}
				};
				// open it
				sub.open(player);
			}
		});
		// super
		super.fillEditor(gui, player, onModif);
	}

	// static methods
	/**
	 * Load an element from a configuration
	 * @return the loaded quest object, or null if couldn't instantiate it for some reason
	 */
	public static QObject load(String id, Parseable parent, ConfigData data, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		// compact
		QObjectType type = null;
		// missing type setting
		data.setContains(data.getConfig().contains(data.getPath() + ".type"));
		if (!data.contains()) {
			data.log("missing primitive setting 'type' (must be a quest object type)");
			return null;
		}
		// invalid type
		type = QObjectType.valueOf(data.getConfig().getString(data.getPath() + ".type", ""));
		if (type == null) {
			data.log("invalid primitive setting 'type' (must be a quest object type)");
			return null;
		}
		// create
		return type.createNew(id, parent, data, true, mandatory, editorSlot, editorIcon, editorDescription, false);
	}

}
