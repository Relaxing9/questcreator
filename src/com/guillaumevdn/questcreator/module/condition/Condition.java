package com.guillaumevdn.questcreator.module.condition;

import java.util.Collection;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.ParseableContainment;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorItem;
import com.guillaumevdn.gcore.lib.parseable.editor.ModifCallback;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPText;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.module.quest.Quest;

public abstract class Condition extends ContainerParseable {

	// base
	private ConditionType type;
	private PPEnum<QuestUserRole> onlyForRole = addComponent(new PPEnum<QuestUserRole>("only_for_role", this, null, QuestUserRole.class, "quest user role", false, 1, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_ONLYFORROLELORE.getLines()));
	private PPBoolean takeAfterCompletion = addComponent(new PPBoolean("take_after_completion", this, "false", false, 2, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_TAKEAFTERCOMPLETIONLORE.getLines()));
	private PPText errorMessage = addComponent(new PPText("error_message", this, Utils.emptyList(), false, 3, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_ERRORMESSAGELORE.getLines()));
	private PPEnum<ConditionErrorMessageType> errorMessageType = addComponent(new PPEnum<ConditionErrorMessageType>("error_message_type", this, ConditionErrorMessageType.LIST.name(), ConditionErrorMessageType.class, "error message type", false, 4, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_ERRORMESSAGETYPELORE.getLines()));

	public Condition(String id, ConditionType type, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "condition", mandatory, editorSlot, editorIcon, editorDescription);
		this.type = type;
	}

	// get
	public ConditionType getType() {
		return type;
	}

	public PPEnum<QuestUserRole> getOnlyForRole() {
		return onlyForRole;
	}

	public QuestUserRole getOnlyForRole(Player parser) {
		return onlyForRole.getParsedValue(parser);
	}

	public PPBoolean getTakeAfterCompletion() {
		return takeAfterCompletion;
	}

	public Boolean getTakeAfterCompletion(Player parser) {
		return takeAfterCompletion.getParsedValue(parser);
	}

	public PPText getErrorMessage() {
		return errorMessage;
	}

	public Text getErrorMessage(Player parser) {
		return errorMessage.getParsedValue(parser);
	}

	public PPEnum<ConditionErrorMessageType> getErrorMessageType() {
		return errorMessageType;
	}

	public ConditionErrorMessageType getErrorMessageType(Player parser) {
		return errorMessageType.getParsedValue(parser);
	}

	// clone
	protected Condition() {
		super();
	}

	@Override
	public Condition clone() {
		Condition clone = (Condition) super.clone();
		clone.type = type;
		return clone;
	}

	/**
	 * @param player the player to check
	 * @param parser the parsing player
	 * @param quest the quest
	 * @return true if the player has the condition
	 */
	public abstract boolean isValid(Player player, Player parser, Quest quest);

	/**
	 * @param parser the parsing player
	 * @param quest the quest
	 * @param the players to check
	 * @return true if all the players have the condition
	 */
	public boolean isValid(Collection<? extends Player> players, Player parser, Quest quest) {
		for (Player player : players) {
			if (!isValid(player, parser, quest)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Take the condition if applicable
	 * @param player the player
	 * @param parser the parsing player
	 * @param quest the quest
	 */
	public abstract void take(Player player, Player parser, Quest quest);

	/**
	 * Take the condition if applicable
	 * @param parser the parsing player
	 * @param quest the quest
	 * @param player the players
	 */
	public void take(Collection<? extends Player> players, Player parser, Quest quest) {
		for (Player player : players) {
			take(player, parser, quest);
		}
	}

	// save
	@Override
	public void save(ConfigData data) {
		super.save(data);
		data.getConfig().set(data.getPath() + ".type", type.getId());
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
	public void fillEditor(final EditorGUI gui, Player player, final ModifCallback onModif) {
		// add type selector
		gui.setRegularItem(new EditorItem("condition_type", 0, Mat.ENDER_CHEST, "§6type", QCEditorLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_TYPELORE.getLines()) {
			@Override
			protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
				// create sub GUI
				String name = Utils.getNewInventoryName(gui.getName(), "type");
				EditorGUI sub = new EditorGUI(getLastData().getPlugin(), gui, name, 9, GUI.SLOTS_0_TO_7) {
					private EditorGUI subThis = this;
					@Override
					protected void fill() {
						// current
						EditorGUI.fillItemCurrent(subThis, player, "type", Utils.asList(type.getId()), null, "condition type", isMandatory(), getEditorIcon(), 0, onModif);
						// select
						setRegularItem(new EditorItem("control_item_select", 2, Mat.ENDER_CHEST, GLocale.GUI_GENERIC_EDITORENUMSELECT.getLine(), GLocale.GUI_GENERIC_EDITORENUMSELECTLORE.getLines()) {
							@Override
							protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
								// selection gui
								EditorGUI subSelection = new EditorGUI(getLastData().getPlugin(), gui, Utils.getNewInventoryName(gui.getName(), "Select"), 54, GUI.SLOTS_0_TO_44) {
									@Override
									protected void fill() {
										// add values
										for (final ConditionType val : ConditionType.values()) {
											final String valName = val.getId();
											setRegularItem(new EditorItem("value_" + valName, -1, Mat.ENDER_CHEST, "§6" + valName, null) {
												@Override
												protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
													Condition curr = Condition.this;
													final Condition result = val.createNew(curr.getId(), curr.getParent(), curr.getLastData().clone(), false, curr.isMandatory(), curr.getEditorSlot(), curr.getEditorIcon(), curr.getEditorDescription());
													// error loading
													if (result == null) {
														player.sendMessage("§cAn unknown error occured, check the console for more details.");
														gui.open(player);
													}
													// success
													else {
														// replace result
														if (Utils.instanceOf(curr.getParent(), ParseableContainment.class)) {
															((ParseableContainment<Condition>) curr.getParent()).replaceContaining(result);
														}
														onModif.callback(subThis, player);
														// create result GUI
														String name = Utils.getNewInventoryName(gui.getName(), result.getId());
														EditorGUI comp = new EditorGUI(result.getLastData().getPlugin(), gui.getParent(), name, result.getEditorSize(), result.getEditorRegularSlots()) {
															private EditorGUI compThis = this;
															@Override
															protected void fill() {
																// back item
																compThis.setPersistentItem(new EditorItem("control_item_back", result.getEditorBackSlot(), Mat.ARROW, GLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
																	@Override
																	protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
																		gui.open(player);
																	}
																});
																// fill
																result.fillEditor(compThis, player, onModif);
															}
														};
														// back item
														comp.setPersistentItem(new EditorItem("control_item_back", result.getEditorBackSlot(), Mat.ARROW, GLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
															@Override
															protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
																gui.getParent().open(player);
															}
														});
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
	 * @return the loaded condition, or null if couldn't instantiate it for some reason
	 */
	public static Condition load(String id, Parseable parent, ConfigData data, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		// compact
		ConditionType type = null;
		// missing type setting
		data.setContains(data.getConfig().contains(data.getPath() + ".type"));
		if (!data.contains()) {
			data.log("missing primitive setting 'type' (must be a condition type)");
			return null;
		}
		// invalid type
		type = ConditionType.valueOf(data.getConfig().getString(data.getPath() + ".type", ""));
		if (type == null) {
			data.log("invalid primitive setting 'type' (must be a condition type)");
			return null;
		}
		// create
		return type.createNew(id, parent, data, true, mandatory, editorSlot, editorIcon, editorDescription);
	}

}
