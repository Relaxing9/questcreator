package com.guillaumevdn.questcreator.editor;

import java.io.File;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.gui.QGui;
import com.guillaumevdn.questcreator.module.model.Model;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.data.RegularDataLink;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorItem;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorSelectionGUI;
import com.guillaumevdn.gcore.lib.parseable.editor.ModifCallback;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.util.input.ChatInput;

public class EditorMainGUI extends EditorGUI {

	// base
	private EditorMainGUI main = this;

	public EditorMainGUI() {
		super(QuestCreator.inst(), null, "QuestCreator editor", 27, 26);
	}

	// methods
	@Override
	protected void fill() {
		// quest models
		setRegularItem(new EditorItem("quest_models", 1, EditorGUI.ICON_QUEST, QCLocale.GUI_QUESTCREATOR_EDITORQUESTS.getLine(), QCLocale.GUI_QUESTCREATOR_EDITORQUESTSLORE.getLines()) {
			@Override
			protected void onClick(final Player player, ClickType clickType, int pageIndex) {
				// sub
				EditorSelectionGUI sub = new EditorSelectionGUI<Model>(QuestCreator.inst(), main, "Quest models") {
					@Override
					protected void fill() {
						super.fill();
						// add values
						int slot = -1;
						for (Model model : Utils.asSortedList(QuestCreator.inst().getModuleManager().getModels().values())) {
							String name = model.getName(player);
							addItem(model, model.getIcon(player), model.getId(), "§6" + model.getId() + (name != null ? " (" + name + ")" : ""), ++slot);
						}
					}
					@Override
					protected boolean doesElementExist(String id) {
						return QuestCreator.inst().getModuleManager().getModel(id) != null;
					}
					@Override
					protected void onElementClick(final Model element, Player player, ClickType clickType, int pageIndex) {
						element.createEditor(this, player, new ModifCallback() {
							@Override
							public void callback(EditorGUI from, Player player) {
								YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), element.getFile(), null, true, false);
								element.save(new RegularDataLink(element, QuestCreator.inst(), "quest model " + element.getId(), config, ""));
								config.save();
							}
						}).open(player);
					}
					@Override
					protected void createElement(String id) {
						Model model = new Model(id, new File(QuestCreator.inst().getQuestsFolder() + "/" + id + ".yml"), null, false, -1, null, null);
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), model.getFile(), null, true, false);
						model.save(new RegularDataLink(model, QuestCreator.inst(), "quest model " + model.getId(), config, ""));
						config.save();
						QuestCreator.inst().getModuleManager().getModels().put(id, model);
					}
					@Override
					protected void deleteElement(Model element) {
						QuestCreator.inst().getModuleManager().getModels().remove(element.getId().toLowerCase());
						if (element.getFile().exists()) {
							File newFile = new File(QuestCreator.inst().getDataFolder() + "/deleted/models/" + element.getId() + "_" + UUID.randomUUID().toString().split("-")[0] + ".yml");
							newFile.getParentFile().mkdirs();
							if (!element.getFile().renameTo(newFile)) {
								if (!element.getFile().delete()) {
									element.getFile().deleteOnExit();
								}
							}
						}
					}
				};
				// open sub
				sub.open(player);
			}
		});
		// global variables
		setRegularItem(new EditorItem("global_variables", 3, Mat.REDSTONE, QCLocale.GUI_QUESTCREATOR_EDITORGLOBALVARIABLES.getLine(), QCLocale.GUI_QUESTCREATOR_EDITORGLOBALVARIABLESLORE.getLines()) {
			@Override
			protected void onClick(Player player, ClickType clickType, int pageIndex) {
				// create sub GUI
				EditorSelectionGUI sub = new EditorSelectionGUI<String>(QuestCreator.inst(), main, "Global variables") {
					@Override
					protected void fill() {
						super.fill();
						// add values
						int slot = -1;
						for (String variable : Utils.asSortedList(QuestCreator.inst().getGlobalVariables().keySet())) {
							addItem(variable, Mat.CHEST, variable, "§6" + variable, ++slot);
						}
					}
					@Override
					protected boolean doesElementExist(String id) {
						return QuestCreator.inst().getGlobalVariables().containsKey(id);
					}
					@Override
					protected void onElementClick(final String element, Player player, ClickType clickType, int pageIndex) {
						player.closeInventory();
						GLocale.MSG_GENERIC_CHATINPUT.send(player);
						GCore.inst().getChatInputs().put(player, new ChatInput() {
							@Override
							public void onChat(Player player, String value) {
								if (!value.replace(" ", "").equalsIgnoreCase("cancel")) {
									// modify and save file
									QuestCreator.inst().getGlobalVariables().put(element, value);
									YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/global_variables.yml"), "global_variables.yml", true, true);
									config.set("global_variables." + element, null);
									config.save();
								}
								open(player);
							}
						});
					}
					@Override
					protected void createElement(String id) {
						QuestCreator.inst().getGlobalVariables().put(id, "variable value §7§l(default)");
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/global_variables.yml"), "global_variables.yml", true, true);
						config.set("global_variables." + id, "variable value §7§l(default)");
						config.save();
					}
					@Override
					protected void deleteElement(String element) {
						QuestCreator.inst().getGlobalVariables().remove(element);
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
		setRegularItem(new EditorItem("registration", 5, Mat.WRITABLE_BOOK, QCLocale.GUI_QUESTCREATOR_EDITORREGISTRATION.getLine(), QCLocale.GUI_QUESTCREATOR_EDITORREGISTRATIONLORE.getLines()) {
			@Override
			protected void onClick(Player player, ClickType clickType, int pageIndex) {
				// create and open sub
				new EditorRegistrationGUI(QuestCreator.inst(), EditorMainGUI.this, "Registration", 9, 8).open(player);
			}
		});
		// guis
		setRegularItem(new EditorItem("guis", 7, Mat.CHEST, QCLocale.GUI_QUESTCREATOR_EDITORGUIS.getLine(), QCLocale.GUI_QUESTCREATOR_EDITORGUISLORE.getLines()) {
			@Override
			protected void onClick(final Player player, ClickType clickType, int pageIndex) {
				// sub
				EditorSelectionGUI sub = new EditorSelectionGUI<QGui>(QuestCreator.inst(), main, "GUI") {
					@Override
					protected void fill() {
						super.fill();
						// add values
						int slot = -1;
						for (QGui gui : Utils.asSortedList(QuestCreator.inst().getModuleManager().getGuis().values())) {
							String name = gui.getName(player);
							addItem(gui, Mat.CHEST, gui.getId(), "§6" + gui.getId() + (name != null ? " (" + name + ")" : ""), ++slot);
						}
					}
					@Override
					protected boolean doesElementExist(String id) {
						return QuestCreator.inst().getModuleManager().getGui(id) != null;
					}
					@Override
					protected void onElementClick(final QGui element, Player player, ClickType clickType, int pageIndex) {
						element.createEditor(this, player, new ModifCallback() {
							@Override
							public void callback(EditorGUI from, Player player) {
								YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), element.getFile(), null, true, false);
								element.save(new RegularDataLink(element, QuestCreator.inst(), "gui " + element.getId(), config, ""));
								config.save();
							}
						}).open(player);
					}
					@Override
					protected void createElement(String id) {
						QGui gui = new QGui(id, new File(QuestCreator.inst().getGuisFolder() + "/" + id + ".yml"), null, false, -1, null, null);
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), gui.getFile(), null, true, false);
						gui.save(new RegularDataLink(gui, QuestCreator.inst(), "gui " + gui.getId(), config, ""));
						config.save();
						QuestCreator.inst().getModuleManager().getGuis().put(id, gui);
					}
					@Override
					protected void deleteElement(QGui element) {
						QuestCreator.inst().getModuleManager().getGuis().remove(element.getId().toLowerCase());
						if (element.getFile().exists()) {
							File newFile = new File(QuestCreator.inst().getDataFolder() + "/deleted/guis/" + element.getId() + "_" + UUID.randomUUID().toString().split("-")[0] + ".yml");
							newFile.getParentFile().mkdirs();
							if (!element.getFile().renameTo(newFile)) {
								if (!element.getFile().delete()) {
									element.getFile().deleteOnExit();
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
