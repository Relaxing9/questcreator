package com.guillaumevdn.questcreator.module.gui;

import java.util.Collection;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.gui.ItemData;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.container.CPItem;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.activator.PlayerStatus;
import com.guillaumevdn.questcreator.module.group.Group;
import com.guillaumevdn.questcreator.module.gui.QGuiItemType.Type;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.ClickType;
import com.guillaumevdn.questcreator.util.parseable.primitive.PPQGuiItemType;

public class QGuiItem extends ContainerParseable {

	// base
	private PPQGuiItemType type = addComponent(new PPQGuiItemType("type", this, null, false, 0, EditorGUI.ICON_TECHNICAL, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_TYPELORE.getLines()));
	private CPItem item = addComponent(new CPItem("item", this, false, 1, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_ITEMLORE.getLines()));
	private PPStringList commands = addComponent(new PPStringList("commands", this, null, false, 2, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_CONTENT_COMMANDSLORE.getLines()));

	public QGuiItem(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "gui content item", mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPQGuiItemType getType() {
		return type;
	}

	public QGuiItemType getType(Player parser) {
		return type.getParsedValue(parser);
	}

	public CPItem getItem() {
		return item;
	}

	public PPStringList getCommands() {
		return commands;
	}

	public List<String> getCommands(Player parser) {
		return commands.getParsedValue(parser);
	}

	// methods
	public QClickeableItem build(final Player parser, QCUser user, List<Quest> userQuests, final StartCause startCause, final ClickType clickTypeInfo, final ClickType clickTypeStart, final ClickType clickTypeStop, final boolean showQuestAvailable, final boolean showQuestProgress, final boolean showQuestCooldown, final boolean showQuestCompleted, final boolean showQuestUnavailable) {
		final QGuiItemType type = getType(parser);
		ItemData item = getItem().getParsedValue(parser);
		if (item != null) item.setId(getId());
		// quest
		if (type.getType().equals(Type.QUEST)) {
			Model model = QuestCreator.inst().getModuleManager().getModel(type.getSetting());
			if (model != null) {
				return QuestCreator.inst().getModuleManager().getGUIQuestItem(parser, user, userQuests, startCause, model, item != null ? item.getSlot() : -1, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
			}
		}
		// quest group
		else if (type.getType().equals(Type.QUEST_GROUP)) {
			Group group = QuestCreator.inst().getModuleManager().getGroup(type.getSetting());
			if (group != null) {
				PlayerStatus status = group.getStatus(parser, startCause);
				QClickeableItem add = getFirstItem(status.getAvailable(), parser, user, userQuests, startCause, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
				if (add == null) add = getFirstItem0(status.getProgress(), parser, user, userQuests, startCause, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
				if (add == null) add = getFirstItem(status.getCooldown().keySet(), parser, user, userQuests, startCause, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
				if (add == null) add = getFirstItem(status.getCompleted(), parser, user, userQuests, startCause, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
				if (add == null) add = getFirstItem(status.getUnavailable(), parser, user, userQuests, startCause, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
				if (add != null) return add;
			}
		}
		// gui
		else if (type.getType().equals(Type.GUI)) {
			if (item != null) {
				return new QClickeableItem(parser, null, QClickeableItem.Type.GUI, item) {
					@Override
					public void onClick(Player player, org.bukkit.event.inventory.ClickType clickType, GUI gui, int pageIndex) {
						QGui other = QuestCreator.inst().getModuleManager().getGui(type.getSetting());
						if (other != null) {
							other.build(parser, startCause).open(player);
						}
					}
				};
			}
		}
		/*// gui group
		else if (type.getType().equals(Type.GUI_GROUP)) {
			if (item != null) {
				return new QClickeableItem(parser, null, QClickeableItem.Type.GUI, item) {
					@Override
					public void onClick(Player player, org.bukkit.event.inventory.ClickType clickType, GUI gui, int pageIndex) {
						Group group = QuestCreator.inst().getModuleManager().getGroup(type.getSetting());
						if (group != null) {
							QGui other = QuestCreator.inst().getModuleManager().getGui(group.getGui(parser));
							if (other != null) {
								other.build(parser, startCause).open(player);
							}
						}
						return true;
					}
				};
			}
		}*/
		// gui active quests
		else if (type.getType().equals(Type.GUI_ACTIVE_QUESTS)) {
			if (item != null) {
				return new QClickeableItem(parser, null, QClickeableItem.Type.GUI, item) {
					@Override
					public void onClick(Player player, org.bukkit.event.inventory.ClickType clickType, GUI gui, int pageIndex) {
						QGui.buildActiveQuests(parser, startCause, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable).open(player);
					}
				};
			}
		}
		// gui ranking
		else if (type.getType().equals(Type.GUI_QUEST_POINTS_RANKING)) {
			if (item != null) {
				String setting = type.getSetting();
				return setting == null ? null : new QClickeableItem(parser, null, QClickeableItem.Type.GUI, item) {
					@Override
					public void onClick(Player player, org.bukkit.event.inventory.ClickType clickType, GUI gui, int pageIndex) {
						QGui.buildRanking(parser, setting).open(player);
					}
				};
			}
		}
		// none
		else if (type.getType().equals(Type.NONE)) {
			if (item != null) {
				return new QClickeableItem(parser, null, QClickeableItem.Type.NONE, item) {
					@Override
					public void onClick(Player player, org.bukkit.event.inventory.ClickType clickType, GUI gui, int pageIndex) {
						// perform commands
						List<String> commands = getCommands(player);
						if (commands != null) {
							for (String command : commands) {
								Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command.replace("{player}", player.getName()));
							}
						}
					}
				};
			}
		}
		// unknown error
		return null;
	}

	private QClickeableItem getFirstItem(Collection<Model> models, Player parser, QCUser user, List<Quest> userQuests, StartCause startCause, ClickType clickTypeInfo, ClickType clickTypeStart, ClickType clickTypeStop, boolean showQuestAvailable, boolean showQuestProgress, boolean showQuestCooldown, boolean showQuestCompleted, boolean showQuestUnavailable) {
		for (Model model : models) {
			QClickeableItem result = QuestCreator.inst().getModuleManager().getGUIQuestItem(parser, user, userQuests, startCause, model, item != null ? item.getSlot(parser) : -1, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
			if (result != null) {
				return result;
			}
		}
		return null;
	}

	private QClickeableItem getFirstItem0(Collection<Quest> quests, Player parser, QCUser user, List<Quest> userQuests, StartCause startCause, ClickType clickTypeInfo, ClickType clickTypeStart, ClickType clickTypeStop, boolean showQuestAvailable, boolean showQuestProgress, boolean showQuestCooldown, boolean showQuestCompleted, boolean showQuestUnavailable) {
		for (Quest quest : quests) {
			QClickeableItem result = QuestCreator.inst().getModuleManager().getGUIQuestItem(parser, user, userQuests, startCause, quest.getModel(), item != null ? item.getSlot(parser) : -1, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
			if (result != null) {
				return result;
			}
		}
		return null;
	}

	// clone
	protected QGuiItem() {
	}

	@Override
	public QGuiItem clone() {
		return (QGuiItem) super.clone();
	}

}
