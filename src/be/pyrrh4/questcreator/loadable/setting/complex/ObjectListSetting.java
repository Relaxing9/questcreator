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
import be.pyrrh4.questcreator.model.object.QObject;
import be.pyrrh4.questcreator.model.object.type.ObjectNoAction;

public class ObjectListSetting extends QCLoadable<ObjectListSetting> {

	// base
	private Map<String, QObject> list = new HashMap<String, QObject>();

	public ObjectListSetting(Loadable<?> parent, String id, boolean mandatory, Mat icon, List<String> description) {
		super(parent, id, mandatory, icon, description);
	}

	// get
	public Map<String, QObject> list() {
		return list;
	}

	// overriden methods
	@Override
	public void loadSettings(YMLConfiguration config, String configRoot) {
		for (String id : config.getKeysForSection(configRoot, false)) {
			String error = loadElement(config, configRoot + "." + id, id);
			loadResult().setError(error);
		}
	}

	private String loadElement(YMLConfiguration config, String configRoot, String id) {
		LoadResult<QObject> result = QObject.load(this, id, config, configRoot, null);
		if (result.getResult() != null) {
			list.put(id, result.getResult());
		}
		return result.getError();
	}

	@Override
	public void saveSettings(YMLConfiguration config, String configRoot) {
		for (QObject elem : Utils.asList(list.values())) {
			elem.saveSettings(config, configRoot + "." + elem.getId());
		}
	}
	
	@Override
	public void loadReset() {
		list.clear();
	}

	@Override
	public void loadEditorReplace(Loadable<?> child, Player player, EditorGUI gui, EditorGUI parent, String name, EditorCallback onModif) {
		if (child instanceof QObject) {
			QObject object = (QObject) child;
			list.put(object.getId(), object);
			object.loadEditorInitialize(parent, name, onModif).open(player);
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
				for (final QObject object : Utils.asObjectSortedList(list.values())) {
					setRegularItem(new EditorItem("object_" + object.getId(), ++slot, Mat.DIAMOND, "§6" + object.getId(), object.loadEditorDescribe(null, true)) {
						@Override
						protected void onClick(Player player, ClickType clickType, int pageIndex) {
							// delete condition
							if (awaitingDelete) {
								awaitingDelete = false;
								// delete and callback
								list.remove(object.getId());
								onModif.callback();
								// open
								guiThis.open(player);
								return;
							}
							// initialize object GUI and open in
							object.loadEditorInitialize(guiThis, "§6" + object.getId(), onModif).open(player);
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
										list.put(value, new ObjectNoAction(ObjectListSetting.this, value));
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
		for (QObject element : Utils.asList(list.values())) {
			if (description.size() >= EditorGUI.MAX_DESC_LENGTH) {
				description.add(spaces + " §7...");
				return description;
			}
			description.add(spaces + "§7> §6" + element.getId() + " §7:");
			description.add(element.loadDescribe(spaces + " ", depth + 1).get(0));// display only the type
			description.add(spaces + "  §7...");
		}
		// return
		return description;
	}

}
