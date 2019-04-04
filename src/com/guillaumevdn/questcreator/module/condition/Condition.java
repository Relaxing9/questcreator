package com.guillaumevdn.questcreator.module.condition;

import java.util.Collection;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.questcreator.QCLocale;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.messenger.Text;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.ListParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.data.CompactDataLink;
import com.guillaumevdn.gcore.lib.parseable.data.DataLink;
import com.guillaumevdn.gcore.lib.parseable.data.RegularDataLink;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorItem;
import com.guillaumevdn.gcore.lib.parseable.editor.ModifCallback;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPText;
import com.guillaumevdn.gcore.lib.util.Utils;

public abstract class Condition extends ContainerParseable {

	// base
	private ConditionType type;
	private PPBoolean forLeaderOnly = addComponent(new PPBoolean("for_leader_only", this, "false", false, 1, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_FORLEADERONLYLORE.getLines()));
	private PPBoolean takeAfterCompletion = addComponent(new PPBoolean("take_after_completion", this, "false", false, 2, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_TAKEAFTERCOMPLETIONLORE.getLines()));
	private PPText errorMessage = addComponent(new PPText("error_message", this, Utils.emptyList(), false, 3, EditorGUI.ICON_STRING_LIST, QCLocale.GUI_QUESTCREATOR_EDITOR_CONDITION_ERRORMESSAGELORE.getLines()));

	public Condition(String id, ConditionType type, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "condition", mandatory, editorSlot, editorIcon, editorDescription);
		this.type = type;
	}

	// get
	public ConditionType getType() {
		return type;
	}

	public PPBoolean getForLeaderOnly() {
		return forLeaderOnly;
	}

	public Boolean getForLeaderOnly(Player parser) {
		return forLeaderOnly.getParsedValue(parser);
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
	 * @return true if the player has the condition
	 */
	public abstract boolean isValid(Player player, Player parser);

	/**
	 * @param the players to check
	 * @param parser the parsing player
	 * @return true if all the players have the condition
	 */
	public boolean isValid(Collection<? extends Player> players, Player parser) {
		for (Player player : players) {
			if (!isValid(player, parser)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Take the condition if applicable
	 * @param player the player
	 * @param parser the parsing player
	 */
	public abstract void take(Player player, Player parser);

	/**
	 * Take the condition if applicable
	 * @param player the players
	 * @param parser the parsing player
	 */
	public void take(Collection<? extends Player> players, Player parser) {
		for (Player player : players) {
			take(player, parser);
		}
	}

	// save
	@Override
	public void save(DataLink data) {
		super.save(data);
		if (data instanceof CompactDataLink) {
			CompactDataLink compact = (CompactDataLink) data;
			compact.setRaw(type.getId() + " " + compact.getRaw());
		} else if (data instanceof RegularDataLink) {
			RegularDataLink regular = (RegularDataLink) data;
			regular.getConfig().set(regular.getPath() + ".type", type.getId());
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
		gui.setRegularItem(new EditorItem("condition_type", 0, Mat.ENDER_CHEST, "§6type", QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_TYPELORE.getLines()) {
			@Override
			protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
				// create sub GUI
				String name = Utils.getNewInventoryName(gui.getName(), "type");
				EditorGUI sub = new EditorGUI(getLastData().getPlugin(), gui, name, 9, 7) {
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
								EditorGUI subSelection = new EditorGUI(getLastData().getPlugin(), gui, Utils.getNewInventoryName(gui.getName(), "Select"), 54, 44) {
									@Override
									protected void fill() {
										// add values
										for (final ConditionType val : ConditionType.values()) {
											final String valName = val.getId();
											setRegularItem(new EditorItem("value_" + valName, -1, Mat.ENDER_CHEST, "§6" + valName, null) {
												@Override
												protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
													Condition curr = Condition.this;
													final Condition result = val.createNew(curr.getId(), curr.getParent(), curr.getLastData().clone(), curr.isMandatory(), curr.getEditorSlot(), curr.getEditorIcon(), curr.getEditorDescription());
													// error loading
													if (result == null) {
														player.sendMessage("§cAn unknown error occured, check the console for more details.");
														gui.open(player);
													}
													// success
													else {
														// replace result
														if (Utils.instanceOf(Condition.this.getParent(), ContainerParseable.class)) {
															((ContainerParseable) Condition.this.getParent()).addComponent(result);
														} else if (Utils.instanceOf(Condition.this.getParent(), ListParseable.class)) {
															((ListParseable<Condition>) Condition.this.getParent()).addElement(result);
														}
														onModif.callback(subThis, player);
														// create result GUI
														String name = Utils.getNewInventoryName(gui.getName(), result.getId());
														EditorGUI comp = new EditorGUI(result.getLastData().getPlugin(), gui.getParent(), name, result.getEditorSize(), result.getEditorMaxRegularSlot()) {
															private EditorGUI compThis = this;
															@Override
															protected void fill() {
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
	public static Condition load(String id, Parseable parent, DataLink data, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		// compact
		ConditionType type = null;
		if (data instanceof CompactDataLink) {
			CompactDataLink compact = (CompactDataLink) data;
			// missing type setting
			if (!compact.getParameters().containsKey("type")) {
				data.log("missing mandatory primitive setting of type condition type");
				return null;
			}
			// invalid type
			type = ConditionType.valueOf(compact.getParameters().get("type"));
			if (type == null) {
				data.log("invalid primitive setting of type condition type");
				return null;
			}
		} else if (data instanceof RegularDataLink) {
			RegularDataLink regular = (RegularDataLink) data;
			// missing type setting
			if (!regular.getConfig().contains(regular.getPath() + ".type")) {
				data.log("missing mandatory primitive setting of type condition type");
				return null;
			}
			// invalid type
			type = ConditionType.valueOf(regular.getConfig().getString(regular.getPath() + ".type", ""));
			if (type == null) {
				data.log("invalid primitive setting of type condition type");
				return null;
			}
		} else {
			return null;
		}
		// create
		return type.createNew(id, parent, data, mandatory, editorSlot, editorIcon, editorDescription);
	}

}
