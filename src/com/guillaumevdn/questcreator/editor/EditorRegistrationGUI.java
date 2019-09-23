package com.guillaumevdn.questcreator.editor;

import java.io.File;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.lib.GPlugin;
import com.guillaumevdn.gcore.lib.configuration.YMLConfiguration;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorItem;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorSelectionGUI;
import com.guillaumevdn.gcore.lib.parseable.editor.ModifCallback;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.gcore.lib.util.Wrapper;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.activator.Activator;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorEnabled;
import com.guillaumevdn.questcreator.module.group.Group;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.model.RegModel;

public class EditorRegistrationGUI extends EditorGUI {

	// base
	public EditorRegistrationGUI(GPlugin plugin, EditorGUI parent, String name, int size, List<Integer> regularItemSlots) {
		super(plugin, parent, name, size, regularItemSlots);
	}

	// methods
	@Override
	protected void fill() {
		// models
		setRegularItem(new EditorItem("models", 2, EditorGUI.ICON_QUEST, QCEditorLocale.GUI_QUESTCREATOR_EDITORREGISTRATION_MODELS.getLine(), QCEditorLocale.GUI_QUESTCREATOR_EDITORREGISTRATION_MODELSLORE.getLines()) {
			@Override
			protected void onClick(final Player player, ClickType clickType, int pageIndex) {
				// sub
				EditorSelectionGUI sub = new EditorSelectionGUI<RegModel>(QuestCreator.inst(), EditorRegistrationGUI.this, "Model registration") {
					@Override
					protected void fill() {
						super.fill();
						// add values
						int slot = -1;
						for (RegModel reg : QuestCreator.inst().getModuleManager().getSortedRegistration()) {
							Mat icon = EditorGUI.ICON_QUEST;
							String name = null;
							Model model = QuestCreator.inst().getModuleManager().getModel(reg.getId());
							if (model != null) {
								Mat modelIcon = model.getIcon(player);
								if (modelIcon != null && !modelIcon.isAir()) icon = modelIcon;
								name = model.getName(player);
							}
							addItem(new Wrapper<RegModel>(reg), icon, reg.getId(), "§6" + reg.getId() + (name != null ? " (" + name + ")" : ""), ++slot);
						}
					}
					@Override
					protected boolean doesElementExist(String id) {
						return QuestCreator.inst().getModuleManager().getModelRegistration(id) != null;
					}
					@Override
					protected void onElementClick(final Wrapper<RegModel> element, Player player, ClickType clickType, int pageIndex) {
						element.getValue().createEditor(this, player, new ModifCallback<RegModel>(element) {
							@Override
							protected void onModif(RegModel instance, EditorGUI from, Player player) {
								YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/registration.yml"), "quests/registration.yml", true, true);
								instance.save(new ConfigData(QuestCreator.inst(), "model registration " + instance.getId(), config, "quests." + instance.getId()));
								config.save();
							}
						}).open(player);
					}
					@Override
					protected void createElement(String id) {
						RegModel element = new RegModel(id, null, false, -1, null, null);
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/registration.yml"), "quests/registration.yml", true, true);
						element.save(new ConfigData(QuestCreator.inst(), "model registration " + element.getId(), config, "quests." + element.getId()));
						config.set("quests." + id + ".activators", Utils.emptyList());// otherwise it doesn't load below
						config.save();
						QuestCreator.inst().getModuleManager().loadRegistration();
					}
					@Override
					protected void deleteElement(Wrapper<RegModel> element) {
						QuestCreator.inst().getModuleManager().getRegistration().remove(element.getValue().getId().toLowerCase());
						QuestCreator.inst().getModuleManager().getSortedRegistration().remove(element.getValue());
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/registration.yml"), "quests/registration.yml", true, true);
						config.set("quests." + element.getValue().getId(), null);
						config.save();
					}
				};
				// open sub
				sub.open(player);
			}
		});
		// activators
		setRegularItem(new EditorItem("activators", 4, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITORREGISTRATION_ACTIVATORS.getLine(), QCEditorLocale.GUI_QUESTCREATOR_EDITORREGISTRATION_ACTIVATORSLORE.getLines()) {
			@Override
			protected void onClick(final Player player, ClickType clickType, int pageIndex) {
				// sub
				EditorSelectionGUI sub = new EditorSelectionGUI<Activator>(QuestCreator.inst(), EditorRegistrationGUI.this, "Activators") {
					@Override
					protected void fill() {
						super.fill();
						// add values
						int slot = -1;
						for (Activator activator : Utils.asSortedList(QuestCreator.inst().getModuleManager().getActivators().values())) {
							addItem(new Wrapper<Activator>(activator), EditorGUI.ICON_TECHNICAL, activator.getId(), "§6" + activator.getId(), ++slot);
						}
					}
					@Override
					protected boolean doesElementExist(String id) {
						return QuestCreator.inst().getModuleManager().getActivator(id) != null;
					}
					@Override
					protected void onElementClick(final Wrapper<Activator> element, Player player, ClickType clickType, int pageIndex) {
						element.getValue().createEditor(this, player, new ModifCallback<Activator>(element) {
							@Override
							protected void onModif(Activator instance, EditorGUI from, Player player) {
								QuestCreator.inst().getModuleManager().getActivators().put(instance.getId().toLowerCase(), instance);// replace instance
								YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/activators.yml"), "quests/activators.yml", true, true);
								instance.save(new ConfigData(QuestCreator.inst(), "activator " + instance.getId(), config, "activators." + instance.getId()));
								config.save();
							}
						}).open(player);
					}
					@Override
					protected void createElement(String id) {
						Activator element = new ActivatorEnabled(id, null, false, -1, EditorGUI.ICON_TECHNICAL, null);
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/activators.yml"), "quests/activators.yml", true, true);
						element.save(new ConfigData(QuestCreator.inst(), "activator " + element.getId(), config, "activators." + element.getId()));
						config.save();
						QuestCreator.inst().getModuleManager().getActivators().put(id, element);
					}
					@Override
					protected void deleteElement(Wrapper<Activator> element) {
						QuestCreator.inst().getModuleManager().getActivators().remove(element.getValue().getId().toLowerCase());
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/activators.yml"), "quests/activators.yml", true, true);
						config.set("activators." + element.getValue().getId(), null);
						config.save();
					}
				};
				// open sub
				sub.open(player);
			}
		});
		// groups
		setRegularItem(new EditorItem("groups", 6, EditorGUI.ICON_GROUP, QCEditorLocale.GUI_QUESTCREATOR_EDITORREGISTRATION_GROUPS.getLine(), QCEditorLocale.GUI_QUESTCREATOR_EDITORREGISTRATION_GROUPSLORE.getLines()) {
			@Override
			protected void onClick(final Player player, ClickType clickType, int pageIndex) {
				// sub
				EditorSelectionGUI sub = new EditorSelectionGUI<Group>(QuestCreator.inst(), EditorRegistrationGUI.this, "Groups") {
					@Override
					protected void fill() {
						super.fill();
						// add values
						int slot = -1;
						for (Group group : Utils.asSortedList(QuestCreator.inst().getModuleManager().getGroups().values())) {
							addItem(new Wrapper<Group>(group), EditorGUI.ICON_TECHNICAL, group.getId(), "§6" + group.getId(), ++slot);
						}
					}
					@Override
					protected boolean doesElementExist(String id) {
						return QuestCreator.inst().getModuleManager().getGroup(id) != null;
					}
					@Override
					protected void onElementClick(final Wrapper<Group> element, Player player, ClickType clickType, int pageIndex) {
						element.getValue().createEditor(this, player, new ModifCallback<Group>(element) {
							@Override
							protected void onModif(Group instance, EditorGUI from, Player player) {
								QuestCreator.inst().getModuleManager().getGroups().put(instance.getId().toLowerCase(), instance);// replace instance
								YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/groups.yml"), "quests/groups.yml", true, true);
								instance.save(new ConfigData(QuestCreator.inst(), "group " + instance.getId(), config, "groups." + instance.getId()));
								config.save();
							}
						}).open(player);
					}
					@Override
					protected void createElement(String id) {
						Group element = new Group(id, null, false, -1, EditorGUI.ICON_GROUP, null);
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/groups.yml"), "quests/groups.yml", true, true);
						element.save(new ConfigData(QuestCreator.inst(), "group " + element.getId(), config, "groups." + element.getId()));
						config.save();
						QuestCreator.inst().getModuleManager().getGroups().put(id, element);
					}
					@Override
					protected void deleteElement(Wrapper<Group> element) {
						QuestCreator.inst().getModuleManager().getGroups().remove(element.getValue().getId().toLowerCase());
						YMLConfiguration config = new YMLConfiguration(QuestCreator.inst(), new File(QuestCreator.inst().getDataFolder() + "/quests/groups.yml"), "quests/groups.yml", true, true);
						config.set("groups." + element.getValue().getId(), null);
						config.save();
					}
				};
				// open sub
				sub.open(player);
			}
		});
		// back
		if (getParent() != null) {
			setPersistentItem(new EditorItem("control_item_back", 8, Mat.ARROW, GLocale.GUI_GENERIC_EDITORITEMBACK.getLine(), null) {
				@Override
				protected void onClick(Player player, ClickType clickType, int pageIndex) {
					getParent().open(player);
				}
			});
		}
	}

}
