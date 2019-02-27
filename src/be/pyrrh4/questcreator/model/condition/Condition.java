package be.pyrrh4.questcreator.model.condition;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import be.pyrrh4.pyrcore.PCLocale;
import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.loadable.LoadResult;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorCallback;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorItem;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingText;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.messenger.Text;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.loadable.QCLoadable;
import be.pyrrh4.questcreator.model.condition.type.ConditionMoney;

public abstract class Condition extends QCLoadable<Condition> {

	// base
	private ConditionType type;

	public Condition(Loadable<?> parent, String id, ConditionType type) {
		super(parent, id, true, EditorGUI.ICON_IMPORTANT, Utils.emptyList());
		this.type = type;
		registerSetting(new SettingBoolean("check_leader_only", "true", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_CHECKLEADERONLYLORE.getLines()));
		registerSetting(new SettingBoolean("take_after_completion", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_TAKEAFTERCOMPLETIONLORE.getLines()));
		registerSetting(new SettingText("error_message", Utils.emptyList(), false, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_ERRORMESSAGELORE.getLines()));
	}

	// get
	public ConditionType getType() {
		return type;
	}

	public Boolean getCheckLeaderOnly(Player parsing) {
		return getSettingBoolean("check_leader_only").getParsed(parsing);
	}

	public Boolean getTakeAfterCompletion(Player parsing) {
		return getSettingBoolean("take_after_completion").getParsed(parsing);
	}

	public Text getErrorMessage(Player parsing) {
		return getSettingText("error_message").getParsed(parsing);
	}

	/**
	 * @param player the player to check
	 * @return true if the player have the condition
	 */
	public abstract boolean isValid(Player player, Player parsingPlayer);

	/**
	 * @param the players to check
	 * @return true if all the players have the condition
	 */
	public boolean isValid(Collection<? extends Player> players, Player parsingPlayer) {
		for (Player player : players) {
			if (!isValid(player, parsingPlayer)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Take the condition if applicable
	 * @param player the player
	 */
	public abstract void take(Player player, Player parsingPlayer);

	/**
	 * Take the condition if applicable
	 * @param player the players
	 */
	public void take(Collection<? extends Player> players, Player parsingPlayer) {
		for (Player player : players) {
			take(player, parsingPlayer);
		}
	}

	// methods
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
		gui.setRegularItem(new EditorItem("condition_type", 0, Mat.ENDER_CHEST, "§6type",
				EditorGUI.fillItemLore(QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_TYPELORE.getLines(), "condition type", Utils.asList("§e" + type.getId()), true)) {
			@Override
			protected void onClick(Player player, ClickType clickType, int pageIndex) {
				// init sub
				EditorGUI subEnum = new EditorGUI(gui, "Select type") {
					private EditorGUI subEnumThis = this;
					@Override
					protected void fill() {
						// values
						int valueSlot = -1;
						for (final ConditionType value : Utils.asObjectSortedList(ConditionType.values())) {
							subEnumThis.setRegularItem(new EditorItem("value_" + value.getId(), ++valueSlot, Mat.ENDER_CHEST, value.getId(), null) {
								@Override
								protected void onClick(Player player, ClickType clickType, int pageIndex) {
									LoadResult<Condition> result = value.createNew(Condition.this.loadParent(), Condition.this.getId());
									// error loading
									if (result.getError() != null) {
										player.sendMessage("§cError : " + result.getError());
										gui.open(player);
									}
									// initialize new GUI and open it
									else {
										// clone generic settings
										Condition res = result.getResult();
										res.getSettingBoolean("check_leader_only").setValue(getSettingBoolean("check_leader_only").getValue());
										res.getSettingBoolean("take_after_completion").setValue(getSettingBoolean("take_after_completion").getValue());
										res.getSettingText("error_message").setValue(getSettingText("error_message").getValue());
										// replace child and open GUI
										Condition.this.loadParent().loadEditorReplace(result.getResult(), player, gui, parent, name, onModif);
										// modif
										onModif.callback();
									}
								}
							});
						}
						// back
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
	 * Load a condition from a configuration
	 * @param path the condition root path
	 * @return the load result
	 */
	public static LoadResult<Condition> load(Loadable<?> parent, String id, YMLConfiguration config, String configRoot, String configErrorPrefix) {
		// missing type setting
		if (!config.contains(configRoot + ".type")) {
			return new LoadResult<Condition>(parent.loadResult().getConfigErrorPrefix(), new ConditionMoney(parent, id), "missing setting of type 'condition type' at '" + configRoot + ".type'", true);
		}

		// invalid type
		ConditionType type = ConditionType.valueOf(config.getString(configRoot + ".type", null));
		if (type == null) {
			return new LoadResult<Condition>(parent.loadResult().getConfigErrorPrefix(), new ConditionMoney(parent, id), "invalid setting of type 'condition type' at '" + configRoot + ".type'", true);
		}

		// create condition
		return type.createNew(parent, id, config, configRoot, configErrorPrefix);
	}

	/**
	 * Load a condition from a configuration
	 * @param path the conditions root path
	 * @return a list of results, or null if no conditions found at this path
	 */
	public static List<LoadResult<Condition>> loadList(Loadable<?> parent, YMLConfiguration config, List<String> configRoots, String configErrorPrefix) {
		List<LoadResult<Condition>> results = new ArrayList<LoadResult<Condition>>();
		for (String conditionPath : configRoots) {
			int idIndex = conditionPath.lastIndexOf(".") + 1;
			String conditionId = idIndex < 0 ? conditionPath : conditionPath.substring(idIndex);
			LoadResult<Condition> result = load(parent, conditionId, config, conditionPath, configErrorPrefix);
			result.setError("(condition " + conditionId + ") " + result.getError(), true);
			results.add(result);
		}
		return results;
	}

}
