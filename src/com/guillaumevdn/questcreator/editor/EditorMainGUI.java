package com.guillaumevdn.questcreator.editor;

import java.io.File;
import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.messenger.JsonMessage;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorItem;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorSelectionGUI;
import com.guillaumevdn.gcore.lib.parseable.editor.ModifCallback;
import com.guillaumevdn.gcore.lib.parseable.placeholder.PlaceholderParser;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.util.Wrapper;
import com.guillaumevdn.gcore.lib.util.input.ChatInput;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.condition.Condition;
import com.guillaumevdn.questcreator.module.condition.type.ConditionMoney;
import com.guillaumevdn.questcreator.module.gui.QGui;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.pool.Pool;

public class EditorMainGUI extends EditorGUI {

	// base
	public EditorMainGUI() {
		super(QuestCreator.inst(), null, "QuestCreator editor", 9, GUI.SLOTS_0_TO_8);
	}

	// methods
	@Override
	protected void fill() {
		// quest models
		setRegularItem(new EditorItem("quest_models", 0, EditorGUI.ICON_QUEST, QCEditorLocale.GUI_QUESTCREATOR_EDITORQUESTS.getLine(), QCEditorLocale.GUI_QUESTCREATOR_EDITORQUESTSLORE.getLines()) {
			@Override
			protected void onClick(final Player player, ClickType clickType, int pageIndex) {
				// sub
				EditorSelectionGUI sub = new EditorSelectionGUI<Model>(QuestCreator.inst(), EditorMainGUI.this, "Quest models") {
					@Override
					protected void fill() {
						super.fill();
						// add values
						int slot = -1;
						for (Model model : Utils.asSortedList(QuestCreator.inst().getModuleManager().getModels().values())) {
							String name = model.getName(player);
							Mat icon = model.getIcon(player);
							if (icon == null || icon.isAir()) icon = EditorGUI.ICON_QUEST;
							addItem(new Wrapper<Model>(model), icon, model.getId(), "§6" + model.getId() + (name != null ? " (" + name + ")" : ""), ++slot);
						}
					}
					@Override
					protected boolean doesElementExist(String id) {
						return QuestCreator.inst().getModuleManager().getModel(id) != null;
					}
					@Override
					protected void onElementClick(final Wrapper<Model> element, Player player, ClickType clickType, int pageIndex) {
						element.getValue().createEditor(this, player, new ModifCallback<Model>(element) {
							@Override
							protected void onModif(Model instance, EditorGUI from, Player player) {
								YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), instance.getFile(), null, true, true);
								instance.save(new ConfigData(QuestCreator.inst(), "quest model " + instance.getId(), config, ""));
								config.save();
							}
						}).open(player);
					}
					@Override
					protected void createElement(String id) {
						Model model = new Model(id, new File(QuestCreator.inst().getQuestModelsFolder() + "/" + id + ".yml"), null, false, -1, null, null);
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), model.getFile(), null, true, true);
						model.save(new ConfigData(QuestCreator.inst(), "quest model " + model.getId(), config, ""));
						config.save();
						QuestCreator.inst().getModuleManager().getModels().put(id, model);
					}
					@Override
					protected void deleteElement(Wrapper<Model> element) {
						QuestCreator.inst().getModuleManager().getModels().remove(element.getValue().getId().toLowerCase());
						if (element.getValue().getFile().exists()) {
							File newFile = new File(QuestCreator.inst().getDataFolder() + "/deleted/models/" + element.getValue().getId() + "_" + UUID.randomUUID().toString().split("-")[0] + ".yml");
							newFile.getParentFile().mkdirs();
							if (!element.getValue().getFile().renameTo(newFile)) {
								if (!element.getValue().getFile().delete()) {
									element.getValue().getFile().deleteOnExit();
								}
							}
						}
					}
				};
				// open sub
				sub.open(player);
			}
		});
		// conditions
		setRegularItem(new EditorItem("conditions", 2, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITORCONDITIONS.getLine(), QCEditorLocale.GUI_QUESTCREATOR_EDITORCONDITIONSLORE.getLines()) {
			@Override
			protected void onClick(final Player player, ClickType clickType, int pageIndex) {
				// sub
				EditorSelectionGUI sub = new EditorSelectionGUI<Condition>(QuestCreator.inst(), EditorMainGUI.this, "Conditions") {
					@Override
					protected void fill() {
						super.fill();
						// add values
						int slot = -1;
						for (Condition condition : Utils.asSortedList(QuestCreator.inst().getModuleManager().getConditions().values())) {
							addItem(new Wrapper<Condition>(condition), EditorGUI.ICON_TECHNICAL, condition.getId(), "§6" + condition.getId(), ++slot);
						}
					}
					@Override
					protected boolean doesElementExist(String id) {
						return QuestCreator.inst().getModuleManager().getCondition(id) != null;
					}
					@Override
					protected void onElementClick(final Wrapper<Condition> element, Player player, ClickType clickType, int pageIndex) {
						element.getValue().createEditor(this, player, new ModifCallback<Condition>(element) {
							@Override
							protected void onModif(Condition instance, EditorGUI from, Player player) {
								QuestCreator.inst().getModuleManager().getConditions().put(instance.getId().toLowerCase(), instance);// replace instance
								YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/conditions.yml"), "quests/conditions.yml", true, true);
								instance.save(new ConfigData(QuestCreator.inst(), "condition " + instance.getId(), config, "conditions." + instance.getId()));
								config.save();
							}
						}).open(player);
					}
					@Override
					protected void createElement(String id) {
						Condition element = new ConditionMoney(id, null, false, -1, null, null);
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/conditions.yml"), "quests/conditions.yml", true, true);
						element.save(new ConfigData(QuestCreator.inst(), "condition " + element.getId(), config, "conditions." + element.getId()));
						config.save();
						QuestCreator.inst().getModuleManager().getConditions().put(id, element);
					}
					@Override
					protected void deleteElement(Wrapper<Condition> element) {
						QuestCreator.inst().getModuleManager().getConditions().remove(element.getValue().getId().toLowerCase());
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/conditions.yml"), "quests/conditions.yml", true, true);
						config.set(element.getValue().getId(), null);
						config.save();
					}
				};
				// open sub
				sub.open(player);
			}
		});
		// global variables
		setRegularItem(new EditorItem("global_variables", 3, Mat.REDSTONE, QCEditorLocale.GUI_QUESTCREATOR_EDITORGLOBALVARIABLES.getLine(), QCEditorLocale.GUI_QUESTCREATOR_EDITORGLOBALVARIABLESLORE.getLines()) {
			@Override
			protected void onClick(Player player, ClickType clickType, int pageIndex) {
				// create sub GUI
				EditorSelectionGUI sub = new EditorSelectionGUI<String>(QuestCreator.inst(), EditorMainGUI.this, "Global variables") {
					@Override
					protected void fill() {
						super.fill();
						// add values
						int slot = -1;
						for (String variable : Utils.asSortedList(QuestCreator.inst().getGlobalVariables().keySet())) {
							List<String> lore = GLocale.GUI_GENERIC_EDITORTEXTLINELORE.getLines("{current}", QuestCreator.inst().getGlobalVariables().get(variable), "{placeholders}", PlaceholderParser.describeAll());
							addItem(new Wrapper<String>(variable), Mat.CHEST, variable, "§6" + variable, lore, ++slot);
						}
					}
					@Override
					protected boolean doesElementExist(String id) {
						return QuestCreator.inst().getGlobalVariables().containsKey(id);
					}
					@Override
					protected void onElementClick(final Wrapper<String> element, Player player, ClickType clickType, int pageIndex) {
						// edit
						if (clickType.isLeftClick()) {
							player.closeInventory();
							JsonMessage json = new JsonMessage();
							for (String str : GLocale.MSG_GENERIC_CHATINPUTMODIFY.getLines()) {
								json.append(str).setClickAsSuggestCmd(QuestCreator.inst().getGlobalVariables().get(element.getValue()).replace("§", "&")).save();
							}
							json.send(player);
							GCore.inst().getChatInputs().put(player, new ChatInput() {
								@Override
								public void onChat(Player player, String value) {
									// replace value
									if (!value.replace(" ", "").equalsIgnoreCase("cancel")) {
										// replace instance
										QuestCreator.inst().getGlobalVariables().put(element.getValue().toLowerCase(), value);
										// modify and save file
										YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/global_variables.yml"), "global_variables.yml", true, true);
										config.set("global_variables." + element, value);
										config.save();
									}
									// re-fill and open
									open(player);
								}
							});
						}
						// delete
						else if (clickType.isRightClick()) {
							// replace instance
							QuestCreator.inst().getGlobalVariables().remove(element.getValue().toLowerCase());
							// modify and save file
							YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/global_variables.yml"), "global_variables.yml", true, true);
							config.set("global_variables." + element, null);
							config.save();
							// re-fill and open
							open(player);
						}
					}
					@Override
					protected void createElement(String id) {
						QuestCreator.inst().getGlobalVariables().put(id, "variable value §8(def)");
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/global_variables.yml"), "global_variables.yml", true, true);
						config.set("global_variables." + id, "variable value §8(def)");
						config.save();
					}
					@Override
					protected void deleteElement(Wrapper<String> element) {
						QuestCreator.inst().getGlobalVariables().remove(element.getValue());
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/global_variables.yml"), "global_variables.yml", true, true);
						config.set("global_variables." + element, null);
						config.save();
					}
				};
				// open sub
				sub.open(player);
			}
		});
		// registration
		setRegularItem(new EditorItem("registration", 5, Mat.WRITABLE_BOOK, QCEditorLocale.GUI_QUESTCREATOR_EDITORREGISTRATION.getLine(), QCEditorLocale.GUI_QUESTCREATOR_EDITORREGISTRATIONLORE.getLines()) {
			@Override
			protected void onClick(Player player, ClickType clickType, int pageIndex) {
				// create and open sub
				new EditorRegistrationGUI(QuestCreator.inst(), EditorMainGUI.this, "Registration", 9, GUI.SLOTS_0_TO_8).open(player);
			}
		});
		// quest pools
		setRegularItem(new EditorItem("quest_pools", 6, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITORQUESTPOOLS.getLine(), QCEditorLocale.GUI_QUESTCREATOR_EDITORQUESTPOOLSLORE.getLines()) {
			@Override
			protected void onClick(final Player player, ClickType clickType, int pageIndex) {
				// sub
				EditorSelectionGUI sub = new EditorSelectionGUI<Pool>(QuestCreator.inst(), EditorMainGUI.this, "GUIs") {
					@Override
					protected void fill() {
						super.fill();
						// add values
						int slot = -1;
						for (Pool pool : Utils.asSortedList(QuestCreator.inst().getModuleManager().getPools().values())) {
							addItem(new Wrapper<Pool>(pool), EditorGUI.ICON_TECHNICAL, pool.getId(), "§6" + pool.getId(), ++slot);
						}
					}
					@Override
					protected boolean doesElementExist(String id) {
						return QuestCreator.inst().getModuleManager().getPool(id) != null;
					}
					@Override
					protected void onElementClick(final Wrapper<Pool> element, Player player, ClickType clickType, int pageIndex) {
						element.getValue().createEditor(this, player, new ModifCallback<Pool>(element) {
							@Override
							protected void onModif(Pool instance, EditorGUI from, Player player) {
								QuestCreator.inst().getModuleManager().getPools().put(instance.getId().toLowerCase(), instance);// replace instance
								YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/pools.yml"), "quests/pools.yml", true, true);
								instance.save(new ConfigData(QuestCreator.inst(), "quest pool " + instance.getId(), config, "pools." + instance.getId()));
								config.save();
							}
						}).open(player);
					}
					@Override
					protected void createElement(String id) {
						Pool pool = new Pool(id, null, false, -1, null, null);
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/pools.yml"), "quests/pools.yml", true, true);
						pool.save(new ConfigData(QuestCreator.inst(), "quest pool " + pool.getId(), config, "pools." + pool.getId()));
						config.save();
						QuestCreator.inst().getModuleManager().getPools().put(id, pool);
					}
					@Override
					protected void deleteElement(Wrapper<Pool> element) {
						QuestCreator.inst().getModuleManager().getPools().remove(element.getValue().getId().toLowerCase());
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/pools.yml"), "quests/pools.yml", true, true);
						if (config.contains("pools." + element.getValue().getId())) {
							config.set("pools." + element.getValue().getId(), null);
							config.save();
						}
					}
				};
				// open sub
				sub.open(player);
			}
		});
		// guis
		setRegularItem(new EditorItem("guis", 8, Mat.CHEST, QCEditorLocale.GUI_QUESTCREATOR_EDITORGUIS.getLine(), QCEditorLocale.GUI_QUESTCREATOR_EDITORGUISLORE.getLines()) {
			@Override
			protected void onClick(final Player player, ClickType clickType, int pageIndex) {
				// sub
				EditorSelectionGUI sub = new EditorSelectionGUI<QGui>(QuestCreator.inst(), EditorMainGUI.this, "GUIs") {
					@Override
					protected void fill() {
						super.fill();
						// add values
						int slot = -1;
						for (QGui gui : Utils.asSortedList(QuestCreator.inst().getModuleManager().getGuis().values())) {
							String name = gui.getName(player);
							addItem(new Wrapper<QGui>(gui), Mat.CHEST, gui.getId(), "§6" + gui.getId() + (name != null ? " (" + name + ")" : ""), ++slot);
						}
					}
					@Override
					protected boolean doesElementExist(String id) {
						return QuestCreator.inst().getModuleManager().getGui(id) != null;
					}
					@Override
					protected void onElementClick(final Wrapper<QGui> element, Player player, ClickType clickType, int pageIndex) {
						element.getValue().createEditor(this, player, new ModifCallback<QGui>(element) {
							@Override
							protected void onModif(QGui instance, EditorGUI from, Player player) {
								YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), instance.getFile(), null, true, true);
								instance.save(new ConfigData(QuestCreator.inst(), "gui " + instance.getId(), config, ""));
								config.save();
							}
						}).open(player);
					}
					@Override
					protected void createElement(String id) {
						QGui gui = new QGui(id, new File(QuestCreator.inst().getGuisFolder() + "/" + id + ".yml"), null, false, -1, null, null);
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), gui.getFile(), null, true, true);
						gui.save(new ConfigData(QuestCreator.inst(), "gui " + gui.getId(), config, ""));
						config.save();
						QuestCreator.inst().getModuleManager().getGuis().put(id, gui);
					}
					@Override
					protected void deleteElement(Wrapper<QGui> element) {
						QuestCreator.inst().getModuleManager().getGuis().remove(element.getValue().getId().toLowerCase());
						if (element.getValue().getFile().exists()) {
							File newFile = new File(QuestCreator.inst().getDataFolder() + "/deleted/guis/" + element.getValue().getId() + "_" + UUID.randomUUID().toString().split("-")[0] + ".yml");
							newFile.getParentFile().mkdirs();
							if (!element.getValue().getFile().renameTo(newFile)) {
								if (!element.getValue().getFile().delete()) {
									element.getValue().getFile().deleteOnExit();
								}
							}
						}
					}
				};
				// open sub
				sub.open(player);
			}
		});
	}

}
