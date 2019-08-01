package com.guillaumevdn.questcreator.util.parseable.list;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.ParseableContainment;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorItem;
import com.guillaumevdn.gcore.lib.parseable.editor.ModifCallback;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.util.Wrapper;
import com.guillaumevdn.gcore.lib.util.input.ChatInput;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.ConditionType;

public class LPCondition extends Parseable implements ParseableContainment<Condition> {

	// base
	private List<String> referencedIds = new ArrayList<String>();// LOWER-CASE
	private Map<String, Condition> localElements = new HashMap<String, Condition>();// LOWER-CASE KEY
	private boolean byReference = false;

	public LPCondition(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public Map<String, Condition> getElements() {
		Map<String, Condition> map;
		if (byReference) {
			map = new HashMap<String, Condition>();
			for (String id : referencedIds) {
				Condition condition = QuestCreator.inst().getModuleManager().getCondition(id);
				if (condition != null) {
					map.put(id, condition);
				} else if (getLastData() != null) {
					getLastData().log("invalid setting (unknown condition with id '" + id + "')");
				}
			}
		} else {
			map = localElements;
		}
		return Collections.unmodifiableMap(map);
	}

	public boolean isByReference() {
		return byReference;
	}

	@Override
	public void replaceContaining(Condition parseable) {
		if (byReference) {
			throw new UnsupportedOperationException("can't replace a containing object in a 'by reference' condition list");
		} else {
			localElements.put(parseable.getId(), parseable);
		}
	}

	// load and save
	@Override
	public boolean hasErrors() {
		if (getLastData() != null && getLastData().getLastError() != null) {
			return true;
		}
		for (Parseable element : getElements().values()) {
			if (element.hasErrors()) {
				return true;
			}
		}
		return false;
	}

	@Override
	public void load(ConfigData data) {
		if (data == null) return;
		// link
		setLastData(data);
		data.setComponent(this);
		// load
		data.setContains(data.getConfig().contains(data.getPath()));
		if (data.contains()) {
			// local : configuration section
			if (data.getConfig().isConfigurationSection(data.getPath())) {
				byReference = false;
				for (String elementId : data.getConfig().getKeysForSection(data.getPath(), false)) {
					ConfigData elementData = new ConfigData(data.getPlugin(), data.getSuperId(), data.getConfig(), data.getPath().isEmpty() ? elementId : data.getPath() + "." + elementId);
					Condition element = Condition.load(elementId = elementId.toLowerCase(), this, elementData, false, -1, getEditorIcon(), null);
					if (element != null) {
						localElements.put(elementId, element);
					}
				}
			}
			// by reference : list
			else {
				byReference = true;
				for (String elementId : data.getConfig().getList(data.getPath(), null)) {
					referencedIds.add(elementId.toLowerCase());
				}
			}
		} else if (isMandatory()) {
			data.log("missing setting (must be a list of condition)");
		}
	}

	@Override
	public void save(ConfigData data) {
		if (data == null) return;
		// link
		setLastData(data);
		data.setComponent(this);
		// local : configuration section
		if (!byReference) {
			data.getConfig().set(data.getPath(), null);
			for (Parseable element : Utils.asSortedList(localElements.values())) {
				element.save(new ConfigData(data.getPlugin(), data.getSuperId(), data.getConfig(), data.getPath().isEmpty() ? element.getId() : data.getPath() + "." + element.getId()));
			}
		}
		// by reference : list
		else {
			data.getConfig().set(data.getPath(), referencedIds);
		}
		// set contains
		data.setContains(data.getConfig().contains(data.getPath()));
	}

	// editor
	@Override
	public List<String> describe(int depth) {
		// by reference
		if (byReference) {
			String spaces = Utils.copyString(" ", depth + 1);
			List<String> val = referencedIds;
			List<String> desc = Utils.emptyList();
			String first = spaces + "§6> " + getId() + " :";
			if (val == null) {
				desc.add(first += " §8(no value)");
			} else if (val.isEmpty()) {
				desc.add(first += " §8(empty value)");
			} else if (val.size() == 1) {
				desc.add(first += " §e" + val.get(0));
			} else {
				desc.add(first);
				for (String v : val) {
					desc.add(spaces + "  §6- §e" + v);
				}
			}
			return desc;
		}
		// local
		else {
			String spaces = Utils.copyString(" ", depth + 1);
			List<String> desc = Utils.asList(spaces + "§6> " + getId() + " :");
			for (Parseable element : Utils.asSortedList(getElements().values())) {
				List<String> sub = element.describe(depth + 1);
				if (depth + 1 == EditorGUI.MAX_DESCRIPTION_DEPTH && sub.size() > 1) {// max depth reached, and sub description is more than one line
					desc.add(spaces + " §6> " + element.getId() + " : §8...");
				} else {
					desc.addAll(sub);
				}
			}
			return desc;
		}
	}

	@Override
	protected void fillEditor(final EditorGUI gui, Player player, final ModifCallback onModif) {
		// by reference
		if (byReference) {
			// current
			EditorGUI.fillItemCurrent(gui, player, getId(), describe(0), getEditorDescription(), "list of registered conditions", isMandatory(), getEditorIcon(), 20, onModif);
			// set line icons
			for (int i = 0; i < referencedIds.size(); ++i) {
				final int index = i;
				gui.setRegularItem(new EditorItem("line_" + index, -1, Mat.PAPER, "§6" + (index + 1), QCEditorLocale.GUI_QUESTCREATOR_EDITORT_CONDITION_NEXTLINELORE.getLines("{current}", referencedIds.get(index))) {
					@Override
					protected void onClick(Player player, ClickType clickType, int pageIndex) {
						// edit
						if (clickType.isLeftClick()) {
							player.closeInventory();
							GLocale.MSG_GENERIC_CHATINPUT.send(player);
							GCore.inst().getChatInputs().put(player, new ChatInput() {
								@Override
								public void onChat(Player player, String value) {
									// replace value
									if (!value.replace(" ", "").equalsIgnoreCase("cancel")) {
										referencedIds.set(index, value.toLowerCase());
										onModif.callback(gui, player);
									}
									// re-fill and open
									gui.open(player);
								}
							});
						}
						// delete
						else if (clickType.isRightClick()) {
							// delete value
							referencedIds.remove(index);
							onModif.callback(gui, player);
							// re-fill and open
							gui.open(player);
						}
					}
				});
			}
			// new line
			gui.setPersistentItem(new EditorItem("control_item_add", 22, Mat.BLAZE_ROD, GLocale.GUI_GENERIC_EDITORITEMADD.getLine(), null) {
				@Override
				protected void onClick(Player player, ClickType clickType, int pageIndex) {
					// add value
					referencedIds.add("condition_id");
					onModif.callback(gui, player);
					// re-fill and open
					gui.open(player);
				}
			});
			// delete
			gui.setPersistentItem(new EditorItem("control_item_delete", 19, Mat.TNT_MINECART, GLocale.GUI_GENERIC_EDITORITEMDELETESELF.getLine(), GLocale.GUI_GENERIC_EDITORITEMDELETESELFLORE.getLines()) {
				@Override
				protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
					// delete value
					referencedIds.clear();
					onModif.callback(gui, player);
					// re-fill and open
					gui.open(player);
				}
			});
			// toggle to local
			gui.setPersistentItem(new EditorItem("control_item_toggle_local", 20, Mat.FURNACE, QCEditorLocale.GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLEMODE.getLine(), QCEditorLocale.GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLETOLOCALLORE.getLines()) {
				@Override
				protected void onClick(Player player, ClickType clickType, int pageIndex) {
					// toggle to local
					byReference = false;
					for (String id : referencedIds) {
						Condition condition = QuestCreator.inst().getModuleManager().getCondition(id);
						if (condition != null) {
							localElements.put(id.toLowerCase(), condition);
						}
					}
					referencedIds.clear();
					// create new gui and unregister the old one
					EditorGUI guiNew = createEditor(gui.getParent(), player, onModif);
					guiNew.open(player);
					gui.unregister();
					// callback
					onModif.callback(guiNew, player);
				}
			});
		}
		// local
		else {
			// delete wrapper
			final Wrapper<Boolean> delete = new Wrapper<Boolean>(false);
			// add elements items
			for (final Condition element : Utils.asSortedList(localElements.values())) {
				// build lore
				List<String> lore = new ArrayList<String>();
				if (element.getEditorDescription() != null) {
					for (String line : element.getEditorDescription()) {
						if (lore.size() >= EditorGUI.MAX_DESCRIPTION_LINES) break;
						lore.add(line);
					}
				}
				for (String line : element.describe(1)) {
					if (lore.size() >= EditorGUI.MAX_DESCRIPTION_LINES) break;
					lore.add(line);
				}
				// set item
				gui.setRegularItem(new EditorItem(element.getId(), element.getEditorSlot(), element.getEditorIcon(), "§6" + element.getId(), lore) {
					@Override
					public void onClick(final Player player, final ClickType clickType, final int pageIndex) {
						// eventually delete
						if (delete.getValue()) {
							delete.setValue(Boolean.FALSE);
							// delete and callback
							localElements.remove(element.getId());
							onModif.callback(gui, player);
							// re-fill and open
							gui.open(player);
							return;
						}
						// create element GUI
						String name = Utils.getNewInventoryName(gui.getName(), element.getId());
						EditorGUI sub = new EditorGUI(element.getLastData().getPlugin(), gui, name, element.getEditorSize(), element.getEditorRegularSlots()) {
							private EditorGUI subThis = this;
							@Override
							protected void fill() {
								// back item
								subThis.setPersistentItem(new EditorItem("control_item_back", element.getEditorBackSlot(), Mat.ARROW, GLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
									@Override
									protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
										gui.open(player);
									}
								});
								// fill
								element.fillEditor(subThis, player, onModif);
							}
						};
						// open it
						sub.open(player);
						return;
					}
				});
			}
			// new item
			gui.setPersistentItem(new EditorItem("control_item_new", 49, Mat.BLAZE_ROD, GLocale.GUI_GENERIC_EDITORITEMADD.getLine(), null) {
				@Override
				protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
					player.closeInventory();
					GLocale.MSG_GENERIC_CHATINPUTID.send(player);
					GCore.inst().getChatInputs().put(player, new ChatInput() {
						@Override
						public void onChat(Player player, String value) {
							if (!value.replace(" ", "").equalsIgnoreCase("cancel")) {
								value = value.replace(" ", "_").toLowerCase();
								if (!Utils.isAlphanumeric(value.replace("_", ""))) {
									GLocale.MSG_GENERIC_INVALIDALPHANUMERIC.send(player, "{plugin}", GCore.inst().getName(), "{error}", value);
								} else if (localElements.containsKey(value)) {
									GLocale.MSG_GENERIC_DUPLICATEELEMENT.send(player, "{id}", value);
								} else {
									// create
									ConfigData elementData = new ConfigData(getLastData().getPlugin(), getLastData().getSuperId(), getLastData().getConfig(), getLastData().getPath().isEmpty() ? value : getLastData().getPath() + "." + value);
									Condition element = ConditionType.MONEY.createNew(value, LPCondition.this, elementData, false, false, -1, getEditorIcon(), null);
									// load, add and callback
									element.load(elementData);
									localElements.put(value, element);
									onModif.callback(gui, player);
								}
							}
							gui.open(player);// re-fill and open
						}
					});
				}
			});
			// delete item
			gui.setPersistentItem(new EditorItem("control_item_delete", 46, Mat.TNT_MINECART, GLocale.GUI_GENERIC_EDITORITEMDELETE.getLine(), GLocale.GUI_GENERIC_EDITORITEMDELETELORE.getLines()) {
				@Override
				protected void onClick(final Player player, final ClickType clickType, final int pageIndex) {
					delete.setValue(Boolean.TRUE);
					GLocale.MSG_GENERIC_DELETEELEMENT.send(player);
				}
			});
			// toggle to reference
			gui.setPersistentItem(new EditorItem("control_item_toggle_reference", 47, Mat.FURNACE, QCEditorLocale.GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLEMODE.getLine(), QCEditorLocale.GUI_QUESTCREATOR_EDITORT_CONDITION_TOGGLETOREFERENCELORE.getLines()) {
				@Override
				protected void onClick(Player player, ClickType clickType, int pageIndex) {
					// toggle to reference
					byReference = true;
					if (!localElements.isEmpty()) {
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/conditions.yml"), "quests/conditions.yml", true, true);
						for (String id : localElements.keySet()) {
							Condition condition = localElements.get(id);
							id = ("condition_" + (condition.getLastData() == null ? "" : condition.getLastData().getSuperId().replace(" ", "_") + "_") + condition.getType().getId() + "_" + UUID.randomUUID().toString().substring(0, 5)).toLowerCase();
							condition.setId(id);
							referencedIds.add(id);
							QuestCreator.inst().getModuleManager().getConditions().put(id, condition);
							condition.save(new ConfigData(QuestCreator.inst(), "condition " + condition.getId(), config, "conditions." + condition.getId()));
						}
						config.save();
						localElements.clear();
					}
					// create new gui and unregister the old one
					EditorGUI guiNew = createEditor(gui.getParent(), player, onModif);
					guiNew.open(player);
					gui.unregister();
					// callback
					onModif.callback(guiNew, player);
				}
			});
		}
	}

	// editor
	@Override
	public int getEditorSize() {
		return byReference ? 27 : 54;
	}

	@Override
	public List<Integer> getEditorRegularSlots() {
		return byReference ? GUI.SLOTS_0_TO_17 : GUI.SLOTS_0_TO_44;
	}

	@Override
	public int getEditorBackSlot() {
		return byReference ? 25 : 52;
	}

	// clone
	protected LPCondition() {
		super();
	}

	@Override
	public LPCondition clone() {
		// clone
		LPCondition clone = (LPCondition) super.clone();
		// clone properties
		clone.referencedIds = Utils.asList(referencedIds);
		clone.byReference = byReference;
		for (String elementId : localElements.keySet()) {
			clone.localElements.put(elementId, localElements.get(elementId).clone());
		}
		// success
		return clone;
	}

}
