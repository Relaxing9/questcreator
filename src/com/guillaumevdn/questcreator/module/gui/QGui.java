package com.guillaumevdn.questcreator.module.gui;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.gui.FilledGUI;
import com.guillaumevdn.gcore.lib.gui.GUI;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ContainerParseable;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPBoolean;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPEnum;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPInteger;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPStringList;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.activator.PlayerStatus;
import com.guillaumevdn.questcreator.module.group.Group;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.ClickType;
import com.guillaumevdn.questcreator.util.parseable.list.LPQGuiItem;

public class QGui extends ContainerParseable {

	// base
	private File file = null;
	private PPString name = addComponent(new PPString("name", this, null, true, 0, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_NAMELORE.getLines()));
	private PPInteger size = addComponent(new PPInteger("size", this, "9", 9, 54, false, 1, EditorGUI.ICON_NUMBER, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_SIZELORE.getLines()));
	private LPQGuiItem content = addComponent(new LPQGuiItem("content", this, false, 2, EditorGUI.ICON_ITEM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_CONTENTLORE.getLines()));
	private PPStringList quests = addComponent(new PPStringList("quests", this, null, false, 3, EditorGUI.ICON_STRING_LIST, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_QUESTSLORE.getLines()));
	private PPEnum<ClickType> clickTypeInfo = addComponent(new PPEnum<ClickType>("click_type_info", this, ClickType.LEFT_CLICK.name(), ClickType.class, "click type", false, 4, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPEINFOLORE.getLines()));
	private PPEnum<ClickType> clickTypeStart = addComponent(new PPEnum<ClickType>("click_type_start", this, ClickType.RIGHT_CLICK.name(), ClickType.class, "click type", false, 5, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPESTARTLORE.getLines()));
	private PPEnum<ClickType> clickTypeStop = addComponent(new PPEnum<ClickType>("click_type_stop", this, ClickType.RIGHT_CLICK.name(), ClickType.class, "click type", false, 6, EditorGUI.ICON_ENUM, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_CLICKTYPESTOPLORE.getLines()));
	private PPBoolean showQuestAvailable = addComponent(new PPBoolean("show_quest_available", this, "true", false, 7, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTAVAILABLELORE.getLines()));
	private PPBoolean showQuestProgress = addComponent(new PPBoolean("show_quest_progress", this, "true", false, 8, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTPROGRESSLORE.getLines()));
	private PPBoolean showQuestCooldown = addComponent(new PPBoolean("show_quest_cooldown", this, "true", false, 9, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTCOOLDOWNLORE.getLines()));
	private PPBoolean showQuestCompleted = addComponent(new PPBoolean("show_quest_completed", this, "true", false, 10, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTCOMPLETEDLORE.getLines()));
	private PPBoolean showQuestUnavailable = addComponent(new PPBoolean("show_quest_unavailable", this, "true", false, 11, EditorGUI.ICON_BOOLEAN, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_GUI_SHOWQUESTUNAVAILABLELORE.getLines()));

	public QGui(String id, File file, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, parent, "gui", mandatory, editorSlot, editorIcon, editorDescription);
		this.file = file;
	}

	// get
	public File getFile() {
		return file;
	}

	public PPString getName() {
		return name;
	}

	public String getName(Player parser) {
		return name.getParsedValue(parser);
	}

	public PPInteger getSize() {
		return size;
	}

	public Integer getSize(Player parser) {
		return size.getParsedValue(parser);
	}

	public LPQGuiItem getContent() {
		return content;
	}

	public PPStringList getQuests() {
		return quests;
	}

	public List<String> getQuests(Player parser) {
		return quests.getParsedValue(parser);
	}

	public List<Model> getAllQuests(Player parser) {
		List<Model> models = new ArrayList<Model>();
		List<String> quests = getQuests(parser);
		if (quests == null) return models;
		// check GUI quests
		for (String quest : quests) {
			if (quest.toLowerCase().startsWith("group:")) {// group
				Group group = QuestCreator.inst().getModuleManager().getGroup(quest.substring("group:".length()));
				if (group != null) {
					List<String> groupQuests = group.getQuests(parser);
					if (groupQuests == null) continue;
					// check group quests
					for (String groupQuest : groupQuests) {
						Model model = QuestCreator.inst().getModuleManager().getModel(groupQuest);
						if (model != null) {
							models.add(model);
						}
					}
				}
			} else {// regular quest
				Model model = QuestCreator.inst().getModuleManager().getModel(quest);
				if (model != null) {
					models.add(model);
				}
			}
		}
		return models;
	}

	public PPEnum<ClickType> getClickTypeInfo() {
		return clickTypeInfo;
	}

	public ClickType getClickTypeInfo(Player parser) {
		return clickTypeInfo.getParsedValue(parser);
	}

	public PPEnum<ClickType> getClickTypeStart() {
		return clickTypeStart;
	}

	public ClickType getClickTypeStart(Player parser) {
		return clickTypeStart.getParsedValue(parser);
	}

	public PPEnum<ClickType> getClickTypeStop() {
		return clickTypeStop;
	}

	public ClickType getClickTypeStop(Player parser) {
		return clickTypeStop.getParsedValue(parser);
	}

	public PPBoolean getShowQuestAvailable() {
		return showQuestAvailable;
	}

	public Boolean getShowQuestAvailable(Player parser) {
		return showQuestAvailable.getParsedValue(parser);
	}

	public PPBoolean getShowQuestProgress() {
		return showQuestProgress;
	}

	public Boolean getShowQuestProgress(Player parser) {
		return showQuestProgress.getParsedValue(parser);
	}

	public PPBoolean getShowQuestCooldown() {
		return showQuestCooldown;
	}

	public Boolean getShowQuestCooldown(Player parser) {
		return showQuestCooldown.getParsedValue(parser);
	}

	public PPBoolean getShowQuestCompleted() {
		return showQuestCompleted;
	}

	public Boolean getShowQuestCompleted(Player parser) {
		return showQuestCompleted.getParsedValue(parser);
	}

	public PPBoolean getShowQuestUnavailable() {
		return showQuestUnavailable;
	}

	public Boolean getShowQuestUnavailable(Player parser) {
		return showQuestUnavailable.getParsedValue(parser);
	}

	// methods
	private static final Comparator<QClickeableItem> QUEST_ITEM_SORTER = new Comparator<QClickeableItem>() {
		@Override
		public int compare(QClickeableItem o1, QClickeableItem o2) {
			return Integer.compare(o1.getType().ordinal(), o2.getType().ordinal());
		}
	};

	public FilledGUI build(final Player parser, final StartCause startCause) {
		String name = getName(parser);
		int size = Utils.getInventorySize(getSize(parser));

		return new FilledGUI(QuestCreator.inst(), name, size, GUI.getRegularItemSlots(0, size - 1)) {

			// fill
			@Override
			protected void fill() {
				// cancel tasks
				cancelCooldownUpdateTasks();
				// parse things
				QCUser user = QCUser.get(parser);
				List<Quest> userQuests = QuestCreator.inst().getData().getQuests().getElements(user.getInfo());
				ClickType clickTypeInfo = getClickTypeInfo(parser);
				ClickType clickTypeStart = getClickTypeStart(parser);
				ClickType clickTypeStop = getClickTypeStop(parser);
				boolean showQuestAvailable = getShowQuestAvailable(parser);
				boolean showQuestProgress = getShowQuestProgress(parser);
				boolean showQuestCooldown = getShowQuestCooldown(parser);
				boolean showQuestCompleted = getShowQuestCompleted(parser);
				boolean showQuestUnavailable = getShowQuestUnavailable(parser);
				List<QClickeableItem> awaiting = new ArrayList<>();
				// content
				for (QGuiItem item : getContent().getElements().values()) {
					QClickeableItem add = item.build(parser, user, userQuests, startCause, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
					if (add != null) {
						// add task
						if (add.getType().equals(QClickeableItem.Type.QUEST_COOLDOWN)) {
							addCooldownUpdateTaskQItem(item, add, user, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
						}
						// add item
						if (add.getItemData().getSlot() >= 0) {
							setRegularItem(add);
						} else {
							awaiting.add(add);
						}
					}
				}
				// quests
				for (Model model : getAllQuests(parser)) {
					QClickeableItem add = QuestCreator.inst().getModuleManager().getGUIQuestItem(parser, user, userQuests, startCause, model, -1, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
					if (add != null) {
						// add task
						if (add.getType().equals(QClickeableItem.Type.QUEST_COOLDOWN)) {
							addCooldownUpdateTaskModel(model, add, user, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
						}
						// add item
						if (add.getItemData().getSlot() >= 0) {
							setRegularItem(add);
						} else {
							awaiting.add(add);
						}
					}
				}
				// sort and add awaiting items
				for (QClickeableItem item : Utils.asSortedList(awaiting, QUEST_ITEM_SORTER)) {
					setRegularItem(item);
				}
			}

			@Override
			protected boolean postFill() {
				return true;
			}

			// cooldown update tasks
			private List<BukkitTask> cooldownUpdateTasks = new ArrayList<BukkitTask>();

			private void addCooldownUpdateTaskQItem(final QGuiItem guiItem, final QClickeableItem item, final QCUser user, final ClickType clickTypeInfo, final ClickType clickTypeStart, final ClickType clickTypeStop, final boolean showQuestAvailable, final boolean showQuestProgress, final boolean showQuestCooldown, final boolean showQuestCompleted, final boolean showQuestUnavailable) {
				cooldownUpdateTasks.add(new BukkitRunnable() {
					private QClickeableItem previous = item;
					@Override
					public void run() {
						// stop
						if (getViewers().isEmpty()) {
							cancel();
							return;
						}
						// get new item
						List<Quest> userQuests = QuestCreator.inst().getData().getQuests().getElements(user.getInfo());
						QClickeableItem add = guiItem.build(parser, user, userQuests, startCause, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
						add.getItemData().setSlot(previous.getItemData().getSlot());
						add.setSlot(previous.getSlot());
						// replace item
						removeRegularItem(previous);
						setRegularItem(add);
						previous = add;
						// eventually cancel task
						if (!add.getType().equals(QClickeableItem.Type.QUEST_COOLDOWN)) {
							cancel();
						}
					}
				}.runTaskTimer(QuestCreator.inst(), 20L, 20L));
			}

			private void addCooldownUpdateTaskModel(final Model model, final QClickeableItem item, final QCUser user, final ClickType clickTypeInfo, final ClickType clickTypeStart, final ClickType clickTypeStop, final boolean showQuestAvailable, final boolean showQuestProgress, final boolean showQuestCooldown, final boolean showQuestCompleted, final boolean showQuestUnavailable) {
				cooldownUpdateTasks.add(new BukkitRunnable() {
					private QClickeableItem previous = item;
					@Override
					public void run() {
						// stop
						if (getViewers().isEmpty()) {
							cancel();
							return;
						}
						// if any exception occurs, just cancel the task
						try {
							// get new item
							List<Quest> userQuests = QuestCreator.inst().getData().getQuests().getElements(user.getInfo());
							QClickeableItem add = QuestCreator.inst().getModuleManager().getGUIQuestItem(parser, user, userQuests, startCause, model, previous.getSlot(), clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
							add.getItemData().setSlot(previous.getItemData().getSlot());
							add.setSlot(previous.getSlot());
							// replace item
							removeRegularItem(previous);
							setRegularItem(add);
							previous = add;
							// eventually cancel task
							if (!add.getType().equals(QClickeableItem.Type.QUEST_COOLDOWN)) {
								cancel();
							}
						} catch (Throwable exception) {
							cancel();
						}
					}
				}.runTaskTimer(QuestCreator.inst(), 20L, 20L));
			}

			private void cancelCooldownUpdateTasks() {
				for (BukkitTask task : cooldownUpdateTasks) {
					task.cancel();
				}
			}

		};
	}

	public static FilledGUI buildStatus(final Player parser, final PlayerStatus status, final StartCause startCause, final ClickType clickTypeInfo, final ClickType clickTypeStart, final ClickType clickTypeStop, final boolean showQuestAvailable, final boolean showQuestProgress, final boolean showQuestCooldown, final boolean showQuestCompleted, final boolean showQuestUnavailable, final PostFillCallback postFill) {
		// get content
		final List<QGuiItem> content = new ArrayList<QGuiItem>();
		for (Quest quest : status.getProgress()) addQuest(quest.getModel(), content);
		for (Model model : status.getAvailable()) addQuest(model, content);
		for (Model model : status.getCooldown().keySet()) addQuest(model, content);
		for (Model model : status.getUnavailable()) addQuest(model, content);
		for (Model model : status.getCompleted()) addQuest(model, content);
		// create GUI
		String name = QCLocale.GUI_QUESTCREATOR_SELECTQUESTNAME.getLine();
		int size = Utils.getInventorySize(content.size());
		return new FilledGUI(QuestCreator.inst(), name, size, GUI.getRegularItemSlots(0, size - 1)) {
			@Override
			protected void fill() {
				QCUser user = QCUser.get(parser);
				List<Quest> userQuests = QuestCreator.inst().getData().getQuests().getElements(user.getInfo());
				// content
				for (QGuiItem item : content) {
					QClickeableItem add = item.build(parser, user, userQuests, startCause, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
					if (add != null) {
						setRegularItem(add);
					}
				}
			}
			@Override
			protected boolean postFill() {
				return postFill.postFill(this);
			}
		};
	}

	public static FilledGUI buildActiveQuests(final Player parser, final StartCause startCause, final ClickType clickTypeInfo, final ClickType clickTypeStart, final ClickType clickTypeStop, final boolean showQuestAvailable, final boolean showQuestProgress, final boolean showQuestCooldown, final boolean showQuestCompleted, final boolean showQuestUnavailable) {
		// get content
		final List<QGuiItem> content = new ArrayList<QGuiItem>();
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(parser))) {
			addQuest(quest.getModel(), content);
		}
		// create GUI
		String name = QCEditorLocale.GUI_QUESTCREATOR_EDITORACTIVEQUESTSNAME.getLine();
		int size = Utils.getInventorySize(content.size());

		return new FilledGUI(QuestCreator.inst(), name, size, GUI.getRegularItemSlots(0, size - 1)) {

			// fill
			@Override
			protected void fill() {
				// cancel tasks
				cancelCooldownUpdateTasks();
				// fill
				QCUser user = QCUser.get(parser);
				List<Quest> userQuests = QuestCreator.inst().getData().getQuests().getElements(user.getInfo());
				// content
				for (QGuiItem item : content) {
					QClickeableItem add = item.build(parser, user, userQuests, startCause, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
					if (add != null) {
						// add task
						if (add.getType().equals(QClickeableItem.Type.QUEST_COOLDOWN)) {
							addCooldownUpdateTaskQItem(item, add, user, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
						}
						// add item
						setRegularItem(add);
					}
				}
			}

			@Override
			protected boolean postFill() {
				return true;
			}

			// cooldown update tasks
			private List<BukkitTask> cooldownUpdateTasks = new ArrayList<BukkitTask>();

			private void addCooldownUpdateTaskQItem(final QGuiItem guiItem, final QClickeableItem item, final QCUser user, final ClickType clickTypeInfo, final ClickType clickTypeStart, final ClickType clickTypeStop, final boolean showQuestAvailable, final boolean showQuestProgress, final boolean showQuestCooldown, final boolean showQuestCompleted, final boolean showQuestUnavailable) {
				cooldownUpdateTasks.add(new BukkitRunnable() {
					private QClickeableItem previous = item;
					@Override
					public void run() {
						// stop
						if (getViewers().isEmpty()) {
							cancel();
							return;
						}
						// if any exception occurs, just cancel the task
						try {
							// get new item
							List<Quest> userQuests = QuestCreator.inst().getData().getQuests().getElements(user.getInfo());
							QClickeableItem add = guiItem.build(parser, user, userQuests, startCause, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable);
							add.getItemData().setSlot(previous.getItemData().getSlot());
							add.setSlot(previous.getSlot());
							// replace item
							removeRegularItem(previous);
							setRegularItem(add);
							previous = add;
							// eventually cancel task
							if (!add.getType().equals(QClickeableItem.Type.QUEST_COOLDOWN)) {
								cancel();
							}
						} catch (Throwable exception) {
							cancel();
						}
					}
				}.runTaskTimer(QuestCreator.inst(), 20L, 20L));
			}

			private void cancelCooldownUpdateTasks() {
				for (BukkitTask task : cooldownUpdateTasks) {
					task.cancel();
				}
			}

			@Override
			protected boolean onClose(List<Player> players, int pageIndex) {
				cancelCooldownUpdateTasks();
				return false;
			}

		};
	}

	public static RankingGUI buildRanking(Player who, String pointsCategory) {
		return new RankingGUI(who, pointsCategory);
	}

	private static void addQuest(Model model, List<QGuiItem> content) {
		QGuiItem item = new QGuiItem("quest_" + model.getId(), null, false, -1, EditorGUI.ICON_QUEST, null);
		item.getType().setValue(Utils.asList(QGuiItemType.Type.QUEST.name() + " " + model.getId()));
		content.add(item);
	}

	// clone
	protected QGui() {
	}

	@Override
	public QGui clone() {
		return (QGui) super.clone();
	}

}
