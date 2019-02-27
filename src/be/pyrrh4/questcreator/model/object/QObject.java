package be.pyrrh4.questcreator.model.object;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.inventory.ClickType;

import be.pyrrh4.pyrcore.PCLocale;
import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.loadable.LoadResult;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorCallback;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorItem;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnumList;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingText;
import be.pyrrh4.pyrcore.lib.loadable.setting.complex.SoundSetting;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.messenger.Text;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.QCLoadable;
import be.pyrrh4.questcreator.loadable.setting.SettingGoto;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.ForbiddenActionType;
import be.pyrrh4.questcreator.model.Goto;
import be.pyrrh4.questcreator.model.object.type.ObjectNoAction;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

/**
 * Represents the configuration and data of a quest object
 */
public abstract class QObject extends QCLoadable<QObject> {

	// base
	private QObjectType type;

	public QObject(Loadable<?> parent, String id, QObjectType type, LocationSetting.Need locationNeed) {
		super(parent, id, true, EditorGUI.ICON_IMPORTANT, Utils.emptyList());
		this.type = type;
		registerSetting(new SettingString("name", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_NAMELORE.getLines()));
		registerSetting(new SettingString("progress_name", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_PROGRESSNAMELORE.getLines()));
		registerSetting(new SettingGoto("goto", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_GOTOLORE.getLines()));
		registerSetting(new SettingText("message", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_MESSAGELORE.getLines()));
		registerSetting(new SettingText("post_message", null, false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_POSTMESSAGELORE.getLines()));
		registerSetting(new SettingInteger("wait", "0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_WAITINGTIMELORE.getLines()));
		registerSetting(new SettingInteger("chance", "100", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_CHANCELORE.getLines()));// TODO : make this a double
		registerSetting(new SettingEnumList<ForbiddenActionType>("forbidden", Utils.emptyList(), false, ForbiddenActionType.class, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_FORBIDDENLORE.getLines()));
		registerSetting(new SoundSetting(this, "sound", false, EditorGUI.ICON_SOUND, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_SOUNDLORE.getLines()));
		registerSetting(new SoundSetting(this, "post_sound", false, EditorGUI.ICON_SOUND, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_POSTSOUNDLORE.getLines()));
		if (!locationNeed.equals(LocationSetting.Need.USELESS)) {
			registerSetting(new LocationSetting(this, "location", locationNeed.equals(LocationSetting.Need.REQUIRED), EditorGUI.ICON_LOCATION, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_LOCATIONLORE.getLines()));
		}
	}

	// get
	public QObjectType getType() {
		return type;
	}

	public String getName(Player parsing) {
		return getSettingString("name").getParsed(parsing);
	}

	public String getProgressName(Player parsing) {
		return getSettingString("progress_name").getParsed(parsing);
	}

	public Goto getGoto(Player parsing) {
		return getSettingGoto("goto").getParsed(parsing);
	}

	public Text getMessage(Player parsing) {
		return getSettingText("message").getParsed(parsing);
	}

	public Text getPostMessage(Player parsing) {
		return getSettingText("post_message").getParsed(parsing);
	}

	public Integer getWait(Player parsing) {
		return getSettingInteger("wait").getParsed(parsing);
	}

	public Integer getChance(Player parsing) {
		return getSettingInteger("chance").getParsed(parsing);
	}

	public List<ForbiddenActionType> getForbidden(Player parsing) {
		return getSettingEnumList("forbidden", ForbiddenActionType.class).getParsed(parsing);
	}

	public SoundSetting getSound() {
		return getLoadSetting("sound", SoundSetting.class);
	}

	public SoundSetting getPostSound() {
		return getLoadSetting("post_sound", SoundSetting.class);
	}

	public LocationSetting getLocation() {
		return getLoadSetting("location", LocationSetting.class);
	}

	// methods
	public void preMessageSound(Quest quest) {
		Player leader = quest.getLeader().getPlayer();
		if (leader == null) return;
		List<Player> players = PCUser.getOnlinePlayers(quest.getUsers());
		// message
		Text message = getMessage(leader);
		if (message != null) {
			message.send(players, quest.getMessageReplacers(true, true));
		}
		// sound
		SoundSetting sound = getSound();
		if (sound.isValid()) {
			sound.play(leader, players);
		}
	}

	public void postMessageSound(Quest quest) {
		Player leader = quest.getLeader().getPlayer();
		if (leader == null) return;
		List<Player> players = PCUser.getOnlinePlayers(quest.getUsers());
		// message
		Text postMessage = getPostMessage(leader);
		if (postMessage != null) {
			postMessage.send(players, quest.getMessageReplacers(true, true));
		}
		// sound
		SoundSetting postSound = getPostSound();
		if (postSound.isValid()) {
			postSound.play(leader, players);
		}
	}

	/** Copy settings to the specified object */
	public void copySettings(QObject other) {
		other.getSettingString("name").setValue(getSettingString("name").getValue());
		other.getSettingString("progress_name").setValue(getSettingString("progress_name").getValue());
		other.getSettingGoto("goto").setValue(getSettingGoto("goto").getValue());
		other.getSettingText("message").setValue(getSettingText("message").getValue());
		other.getSettingText("post_message").setValue(getSettingText("post_message").getValue());
		other.getSettingInteger("wait").setValue(getSettingInteger("wait").getValue());
		other.getSettingInteger("chance").setValue(getSettingInteger("chance").getValue());
		other.getSettingEnumList("forbidden", ForbiddenActionType.class).setValue(getSettingEnumList("forbidden", ForbiddenActionType.class).getValue());
		getLoadSetting("sound", SoundSetting.class).copySettings(other.getLoadSetting("sound", SoundSetting.class));
		getLoadSetting("post_sound", SoundSetting.class).copySettings(other.getLoadSetting("post_sound", SoundSetting.class));
		if (getSettings().containsKey("location") && other.getSettings().containsKey("location")) getLoadSetting("location", LocationSetting.class).copySettings(other.getLoadSetting("location", LocationSetting.class));
	}

	/**
	 * Initializes the object (load settings such as NPC or location instances) and set the progress goal and progress. Goal should at least be 1 in every case.
	 * @param quest the quest
	 * @param progress a new progression object initialized with current progress set to 0 and goal set to 1.
	 */
	public abstract void initialize(Quest quest, BranchProgression branch, ObjectProgression progress);

	/**
	 * Either check if the player has made any progress (if this is a player object) or perform an action (if this is a server object). This should not be called on special objects such as GROUP, NO_ACTION or DIVERGE.
	 * <br/>This method is called every second or when a corresponding type event is fired ONLY IF the progress is not completed already
	 * <br/>Don't forget to increment the progress AND to return the correct result.
	 * @param quest the quest
	 * @param progress the current progression for this object
	 * @param rawEvent the event, null if it was a timer call
	 * @param player the player, null if it was a timer call
	 * @return a result depending on the quest object type and actions performed
	 */
	public abstract CallResult progress(Quest quest, BranchProgression activeBranch, ObjectProgression progress, Event rawEvent, Player player);

	// log error
	private static long nextErrorLog = 0L;

	protected static void logError(String message) {
		if (nextErrorLog > System.currentTimeMillis()) return;
		nextErrorLog = System.currentTimeMillis() + 5000L;
		QuestCreator.inst().error(message);
	}

	// overriden
	@Override
	public List<String> loadDescribe(String spaces, int depth) {
		List<String> desc = super.loadDescribe(spaces, depth);
		desc.add(0, spaces + "§7> §6type §7: §e" + type.getId());
		return desc;
	}

	@Override
	public void saveSettings(YMLConfiguration config, String configRoot) {
		super.saveSettings(config, configRoot);
		config.set(configRoot + ".type", type.getId());
	}

	@Override
	public int loadEditorFillReplacers(final EditorGUI gui, final EditorGUI parent, final String name, final EditorCallback onModif) {
		// add item
		gui.setRegularItem(new EditorItem("object_type", 0, Mat.ENDER_CHEST, "§6type",
				EditorGUI.fillItemLore(QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TYPELORE.getLines(), "object type", Utils.asList("§e" + type.getId()), true)) {
			@Override
			protected void onClick(Player player, ClickType clickType, int pageIndex) {
				// init sub
				EditorGUI subEnum = new EditorGUI(gui, "Select type") {
					private EditorGUI subEnumThis = this;
					@Override
					protected void fill() {
						// values
						int valueSlot = -1;
						for (final QObjectType value : Utils.asObjectSortedList(QObjectType.values())) {
							subEnumThis.setRegularItem(new EditorItem("value_" + value.getId(), ++valueSlot, Mat.ENDER_CHEST, value.getId(), null) {
								@Override
								protected void onClick(Player player, ClickType clickType, int pageIndex) {
									LoadResult<QObject> result = value.createNew(QObject.this.loadParent(), QObject.this.getId());
									// error loading
									if (result.getError() != null) {
										player.sendMessage("§cError : " + result.getError());
										gui.open(player);
									}
									// initialize new GUI and open it
									else {
										// clone generic settings
										QObject res = result.getResult();
										res.getSettingString("name").setValue(getSettingString("name").getValue());
										res.getSettingString("progress_name").setValue(getSettingString("progress_name").getValue());
										res.getSettingGoto("goto").setValue(getSettingGoto("goto").getValue());
										res.getSettingText("message").setValue(getSettingText("message").getValue());
										res.getSettingText("post_message").setValue(getSettingText("post_message").getValue());
										res.getSettingInteger("wait").setValue(getSettingInteger("wait").getValue());
										res.getSettingInteger("chance").setValue(getSettingInteger("chance").getValue());
										res.getSettingEnumList("forbidden", ForbiddenActionType.class).setValue(getSettingEnumList("forbidden", ForbiddenActionType.class).getValue());
										res.getLoadSettings().remove("sound");
										res.registerSetting(getLoadSetting("sound", SoundSetting.class));
										res.getLoadSettings().remove("post_sound");
										res.registerSetting(getLoadSetting("post_sound", SoundSetting.class));
										if (res.getLoadSettings().containsKey("location") && getLoadSettings().containsKey("location")) {
											res.getLoadSettings().remove("location");
											res.registerSetting(getLoadSetting("location", LocationSetting.class).clone());
										}
										// replace child and open GUI
										QObject.this.loadParent().loadEditorReplace(res, player, gui, parent, name, onModif);
										// modif
										onModif.callback();
									}
								}
							});
						}
						// backOsw
						subEnumThis.setPersistentItem(new EditorItem("back", 52, Mat.ARROW, PCLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
							@Override
							protected void onClick(Player player, ClickType clickType, int pageIndex) {
								gui.open(player);
							}
						});
					}
				};
				// open sub
				subEnum.open(player);
			}
		});
		// return
		return 1;
	}

	// static methods
	/**
	 * Load an object from a configuration
	 * @param objectId the object id
	 * @param config the configuration
	 * @param path the object root path
	 * @return the load result
	 */
	public static LoadResult<QObject> load(Loadable<?> parent, String id, YMLConfiguration config, String configRoot, String configErrorPrefix) {
		// no type in config
		if (!config.contains(configRoot + ".type")) {
			return new LoadResult<QObject>(parent.loadResult().getConfigErrorPrefix(), new ObjectNoAction(parent, id), "missing setting of type 'object type' at '" + configRoot + ".type'", true);
		}

		// invalid type
		QObjectType type = QObjectType.valueOf(config.getString(configRoot + ".type", null));
		if (type == null) {
			return new LoadResult<QObject>(parent.loadResult().getConfigErrorPrefix(), new ObjectNoAction(parent, id), "invalid setting of type 'object type' at '" + configRoot + ".type'", true);
		}

		// create new
		return type.createNew(parent, id, config, configRoot, configErrorPrefix);
	}

	// call result
	public static enum CallResult {

		// values
		NONE,
		PROGRESS,
		COMPLETE;

		// methods
		public boolean isAtLeast(CallResult other) {
			return ordinal() >= other.ordinal();
		}

	}

}
