package be.pyrrh4.questcreator.loadable.setting.complex;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import be.pyrrh4.pyrcore.PCLocale;
import be.pyrrh4.pyrcore.PyrCore;
import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.loadable.LoadResult;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorCallback;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorItem;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.pyrcore.lib.util.input.ChatInput;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.loadable.QCLoadable;
import be.pyrrh4.questcreator.model.condition.Condition;
import be.pyrrh4.questcreator.model.condition.type.ConditionMoney;

public class ConditionListSetting extends QCLoadable<ConditionListSetting> {

	// base
	private Map<String, Condition> list = new HashMap<String, Condition>();

	public ConditionListSetting(Loadable<?> parent, String id, boolean mandatory, Mat icon, List<String> description) {
		super(parent, id, mandatory, icon, description);
	}

	// get
	public Map<String, Condition> list() {
		return list;
	}

	public void addSample() {
		list.put("1", new ConditionMoney(this, "1"));
	}

	// overriden methods
	@Override
	public void loadSettings(YMLConfiguration config, String configRoot) {
		for (String id : config.getKeysForSection(configRoot, false)) {
			loadResult().setError(loadElement(config, configRoot + "." + id, id));
		}
	}

	private String loadElement(YMLConfiguration config, String configRoot, String id) {
		LoadResult<Condition> result = Condition.load(this, id, config, configRoot, null);
		if (result.getResult() != null) {
			list.put(id, result.getResult());
		}
		return result.getError();
	}

	@Override
	public void saveSettings(YMLConfiguration config, String configRoot) {
		for (Condition elem : Utils.asList(list.values())) {
			elem.saveSettings(config, configRoot + "." + elem.getId());
		}
	}

	@Override
	public void loadReset() {
		list.clear();
	}

	@Override
	public void loadEditorReplace(Loadable<?> child, Player player, EditorGUI gui, EditorGUI parent, String name, EditorCallback onModif) {
		if (child instanceof Condition) {
			Condition condition = (Condition) child;
			list.put(condition.getId(), condition);
			condition.loadEditorInitialize(parent, name, onModif).open(player);
		}
	}

	@Override
	public EditorGUI loadEditorInitialize(final EditorGUI parent, String name, final EditorCallback onModif) {
		// gui
		EditorGUI gui = new EditorGUI(parent, name) {
			private final EditorGUI guiThis = this;
			private boolean awaitingDelete = false;
			@Override
			protected void fill() {
				// add conditions
				int slot = -1;
				for (final Condition condition : Utils.asObjectSortedList(list.values())) {
					setRegularItem(new EditorItem("condition_" + condition.getId(), ++slot, Mat.DIAMOND, "§6" + condition.getId(), condition.loadEditorDescribe(null, true)) {
						@Override
						protected void onClick(Player player, ClickType clickType, int pageIndex) {
							// delete condition
							if (awaitingDelete) {
								awaitingDelete = false;
								// delete and callback
								list.remove(condition.getId());
								onModif.callback();
								// open
								guiThis.open(player);
								return;
							}
							// initialize condition GUI and open in
							condition.loadEditorInitialize(guiThis, "§6" + condition.getId(), onModif).open(player);
						}
					});
				}
				// new
				setPersistentItem(new EditorItem("add", 49, Mat.BLAZE_ROD, PCLocale.GUI_GENERIC_EDITORITEMADD.getLine(), null) {
					@Override
					protected void onClick(Player player, ClickType clickType, int pageIndex) {
						player.closeInventory();
						PCLocale.MSG_GENERIC_CHATINPUTID.send(player);
						PyrCore.inst().getChatInputs().put(player, new ChatInput() {
							@Override
							public void onChat(Player player, String value) {
								if (!value.replace(" ", "").equalsIgnoreCase("cancel")) {
									value = value.replace(" ", "_").toLowerCase();
									if (!Utils.isAlphanumeric(value.replace("_", ""))) {
										PCLocale.MSG_GENERIC_INVALIDALPHANUMERIC.send(player, "{plugin}", QuestCreator.inst().getName(), "{error}", value);
									} else if (list.containsKey(value)) {
										PCLocale.MSG_GENERIC_DUPLICATEELEMENT.send(player, "{id}", value);
									} else {
										list.put(value, new ConditionMoney(ConditionListSetting.this, value));
										onModif.callback();
									}
								}
								guiThis.open(player);
							}
						});
					}
				});
				// delete
				setPersistentItem(new EditorItem("delete", 46, Mat.TNT_MINECART, PCLocale.GUI_GENERIC_EDITORITEMDELETE.getLine(), PCLocale.GUI_GENERIC_EDITORITEMDELETELORE.getLines()) {
					@Override
					protected void onClick(Player player, ClickType clickType, int pageIndex) {
						awaitingDelete = true;
					}
				});
				// back
				setPersistentItem(new EditorItem("back", 52, Mat.ARROW, PCLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
					@Override
					protected void onClick(Player player, ClickType clickType, int pageIndex) {
						parent.open(player);
					}
				});
			}
		};
		// return
		return gui;
	}

	@Override
	public List<String> loadDescribe(String spaces, int depth) {
		// too deep
		if (depth >= 3) {
			return Utils.asList(spaces + " §7...");
		}
		// super
		List<String> description = super.loadDescribe(spaces, depth);
		// describe list elements
		for (Condition element : Utils.asList(list.values())) {
			if (description.size() >= EditorGUI.MAX_DESC_LENGTH) {
				description.add(spaces + " §7...");
				return description;
			}
			description.add(spaces + "§7> §6" + element.getId() + " §7:");
			description.add(element.loadDescribe(spaces + " ", depth + 1).get(0));// only add the type
			description.add(spaces + "  §7...");
		}
		// return
		return description;
	}

}
