package be.pyrrh4.questcreator.loadable.editor;

import java.io.File;
import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import be.pyrrh4.pyrcore.PCLocale;
import be.pyrrh4.pyrcore.PyrCore;
import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.gui.ItemData;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorCallback;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.loadable.editor.EditorItem;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.pyrcore.lib.util.input.ChatInput;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.Model;
import be.pyrrh4.questcreator.model.category.Category;

public class MainEditorGUI extends EditorGUI {

	public MainEditorGUI() {
		super(null, "QuestCreator editor", 9, 8);
	}

	private final MainEditorGUI main = this;

	@Override
	protected void fill() {
		// quests
		setRegularItem(new EditorItem("models", 2, Mat.DIAMOND_PICKAXE, QCLocale.GUI_QUESTCREATOR_EDITORQUESTS.getLine(), QCLocale.GUI_QUESTCREATOR_EDITORQUESTSLORE.getLines()) {
			@Override
			protected void onClick(Player player, ClickType clickType, int pageIndex) {
				// sub
				EditorGUI sub = new EditorGUI(main, "Models") {
					private final EditorGUI subThis = this;
					private boolean awaitingDelete = false;
					@Override
					protected void fill() {
						// add quest models
						List<String> itemsIds = Utils.asList("item_available", "item_available_category", "item_progress", "item_cooldown", "item_completed", "item_unavailable");
						int slot = -1;
						for (final Model model : QuestCreator.inst().getModelManager().getModels().values()) {
							// find mat
							Mat type = null;
							for (String itemId : itemsIds) {
								ItemData item = model.getItem(null, itemId, null);
								if (item != null && !item.getType().isAir()) {
									type = item.getType();
									break;
								}
							}
							if (type == null || type.isAir()) type = Mat.DIAMOND_PICKAXE;
							// add item
							setRegularItem(new EditorItem("model_" + model.getId(), ++slot, type, "§6" + model.getId(), model.loadEditorDescribe(null, true)) {
								@Override
								protected void onClick(Player player, ClickType clickType, int pageIndex) {
									// delete model
									if (awaitingDelete) {
										awaitingDelete = false;
										// delete and move file
										QuestCreator.inst().getModelManager().getModels().remove(model.getId().toLowerCase());
										if (model.getFile().exists()) {
											File newFile = new File(QuestCreator.inst().getDataFolder() + "/quests_deleted/" + UUID.randomUUID().toString().split("-")[0] + "_" + model.getId() + ".yml");
											newFile.getParentFile().mkdirs();
											if (!model.getFile().renameTo(newFile)) {
												if (!model.getFile().delete()) {
													model.getFile().deleteOnExit();
												}
											}
										}
										// open
										subThis.open(player);
										return;
									}
									// initialize model GUI and open it
									model.loadEditorInitialize(subThis, "§6" + model.getId(), new EditorCallback() {
										@Override
										public void callback() {
											YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), model.getFile(), null, true, false);
											model.saveSettings(config, "");
											config.save();
										}
									}).open(player);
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
											} else if (QuestCreator.inst().getModelManager().getModel(value) != null) {
												PCLocale.MSG_GENERIC_DUPLICATEELEMENT.send(player, "{id}", value);
											} else {
												Model model = new Model(value, new File(QuestCreator.inst().getQuestsFolder() + "/" + value + ".yml"));
												YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), model.getFile(), null, true, false);
												model.saveSettings(config, "");
												config.save();
												QuestCreator.inst().getModelManager().getModels().put(value, model);
											}
										}
										subThis.open(player);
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
								main.open(player);
							}
						});
					}
				};
				// open sub
				sub.open(player);
			}
		});
		// categories
		setRegularItem(new EditorItem("categories", 4, Mat.WRITABLE_BOOK, QCLocale.GUI_QUESTCREATOR_EDITORCATEGORIES.getLine(), QCLocale.GUI_QUESTCREATOR_EDITORCATEGORIESLORE.getLines()) {
			@Override
			protected void onClick(Player player, ClickType clickType, int pageIndex) {
				// sub
				EditorGUI sub = new EditorGUI(main, "Categories") {
					private final EditorGUI subThis = this;
					private boolean awaitingDelete = false;
					@Override
					protected void fill() {
						// add categories
						int slot = -1;
						for (final Category category : QuestCreator.inst().getModelManager().getCategories().values()) {
							if (category.getId().startsWith("compact_npc_")) continue;
							setRegularItem(new EditorItem("category_" + category.getId(), ++slot, Mat.WRITABLE_BOOK, "§6" + category.getId(), category.loadEditorDescribe(null, true)) {
								@Override
								protected void onClick(Player player, ClickType clickType, int pageIndex) {
									// delete category
									if (awaitingDelete) {
										awaitingDelete = false;
										// delete and save file
										QuestCreator.inst().getModelManager().getCategories().remove(category.getId().toLowerCase());
										YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/categories.yml"), "categories.yml", true, true);
										config.set("categories." + category.getId(), null);
										config.save();
										// open
										subThis.open(player);
										return;
									}
									// initialize category GUI and open it
									category.loadEditorInitialize(subThis, "§6" + category.getId(), new EditorCallback() {
										@Override
										public void callback() {
											YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/categories.yml"), "categories.yml", true, true);
											category.saveSettings(config, "categories." + category.getId());
											config.save();
										}
									}).open(player);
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
											} else if (QuestCreator.inst().getModelManager().getCategory(value) != null) {
												PCLocale.MSG_GENERIC_DUPLICATEELEMENT.send(player, "{id}", value);
											} else {
												Category category = new Category(value);
												YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/categories.yml"), "categories.yml", true, true);
												category.saveSettings(config, "categories." + category.getId());
												config.save();
												QuestCreator.inst().getModelManager().getCategories().put(value, category);
											}
										}
										subThis.open(player);
									}
								});
							}
						});
						// TODO : since we have this thing (new, delete, etc) copied like 4 times, do a specific EditorGUI for that, like selector or something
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
								main.open(player);
							}
						});
					}
				};
				// open sub
				sub.open(player);
			}
		});
		// categories
		setRegularItem(new EditorItem("global_variables", 6, Mat.REDSTONE, QCLocale.GUI_QUESTCREATOR_EDITORGLOBALVARIABLES.getLine(), QCLocale.GUI_QUESTCREATOR_EDITORGLOBALVARIABLESLORE.getLines()) {
			@Override
			protected void onClick(Player player, ClickType clickType, int pageIndex) {
				// sub
				EditorGUI sub = new EditorGUI(main, "Global variables") {
					private final EditorGUI subThis = this;
					private boolean awaitingDelete = false;
					@Override
					protected void fill() {
						// add variables
						int slot = -1;
						for (final String variable : Utils.asSortedList(QuestCreator.inst().getGlobalVariables().keySet())) {
							setRegularItem(new EditorItem("variable_" + variable, ++slot, Mat.REDSTONE, "§6" + variable, Utils.asList("§5Current value : §e" + QuestCreator.inst().getGlobalVariable(variable))) {
								@Override
								protected void onClick(Player player, ClickType clickType, int pageIndex) {
									// delete variable
									if (awaitingDelete) {
										awaitingDelete = false;
										// delete and save file
										QuestCreator.inst().getGlobalVariables().remove(variable);
										YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/gvariables.yml"), "gvariables.yml", true, true);
										config.set("global_variables." + variable, null);
										config.save();
										// open
										subThis.open(player);
										return;
									}
									// edit variable
									player.closeInventory();
									PCLocale.MSG_GENERIC_CHATINPUT.send(player);
									PyrCore.inst().getChatInputs().put(player, new ChatInput() {
										@Override
										public void onChat(Player player, String value) {
											if (!value.replace(" ", "").equalsIgnoreCase("cancel")) {
												// modify and save file
												QuestCreator.inst().getGlobalVariables().put(variable, value);
												YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/gvariables.yml"), "gvariables.yml", true, true);
												config.set("global_variables." + variable, null);
												config.save();
											}
											subThis.open(player);
										}
									});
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
											// not alphanumeric
											if (!Utils.isAlphanumeric(value.replace("_", ""))) {
												PCLocale.MSG_GENERIC_INVALIDALPHANUMERIC.send(player, "{plugin}", QuestCreator.inst().getName(), "{error}", value);
											}
											// element already exists
											else if (QuestCreator.inst().getModelManager().getCategory(value) != null) {
												PCLocale.MSG_GENERIC_DUPLICATEELEMENT.send(player, "{id}", value);
											}
											// create and save file
											else {
												QuestCreator.inst().getGlobalVariables().put(value, "variable value §7§l(default)");
												YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/gvariables.yml"), "gvariables.yml", true, true);
												config.set("global_variables." + value, "variable value §7§l(default)");
												config.save();
											}
										}
										subThis.open(player);
									}
								});
							}
						});
						// TODO : since we have this thing (new, delete, etc) copied like 5 times, do a specific EditorGUI for that, like selector or something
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
								main.open(player);
							}
						});
					}
				};
				// open sub
				sub.open(player);
			}
		});
	}
}
