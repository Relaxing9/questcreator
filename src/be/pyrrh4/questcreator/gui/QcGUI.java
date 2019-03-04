package be.pyrrh4.questcreator.gui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.gui.ClickTolerance;
import be.pyrrh4.pyrcore.lib.gui.ClickeableItem;
import be.pyrrh4.pyrcore.lib.gui.GUI;
import be.pyrrh4.pyrcore.lib.gui.ItemData;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QCPerm;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.Model;
import be.pyrrh4.questcreator.model.category.Category;
import be.pyrrh4.questcreator.model.category.PlayerStatus;
import be.pyrrh4.questcreator.model.category.activator.ActivatorType;
import be.pyrrh4.questcreator.model.util.StartCause;
import be.pyrrh4.questcreator.model.util.StopCause;
import be.pyrrh4.questcreator.quest.QuestManager.CheckResult;

public class QcGUI extends GUI {

	// base
	public QcGUI(final String fromGUIId, final Player target, final Category category, final StartCause customClickStartCause) {
		this(fromGUIId, target, category, customClickStartCause, null);
	}

	private QcGUI(final String fromGUIId, final Player target, final Category category, final StartCause customClickStartCause, PlayerStatus status) {
		super(QuestCreator.inst(), category.getGuiName(target),
				Utils.getInventorySize((status = category.getStatusFor(target, customClickStartCause != null ? customClickStartCause : StartCause.GUI_CLICK)).getTotalSize()),
				53, true, ClickTolerance.ONLY_TOP, QuestCreator.inst().getGuiManager().ITEM_PAGE_PREVIOUS, null/*TODO : add item page previous empty*/, QuestCreator.inst().getGuiManager().ITEM_PAGE_NEXT, null);

		// add content
		QCUser targetUser = QCUser.get(target);
		List<Model> models = Utils.asListMultiple(status.getAvailable(), status.getInProgress(), status.getInCooldown().keySet(), status.getCompleted(), status.getUnavailable());
		Boolean showCooldown = category.getGuiShowCooldown(target);
		Boolean showCompleted = category.getGuiShowCompleted(target);
		Boolean showUnavailable = category.getGuiShowUnavailable(target);
		for (final Model model : models) {
			if (model.loadResult().getError() != null) {
				QuestCreator.inst().warning("Could not add model " + model.getId() + " to category GUI " + category.getId() + " : it was loaded with errors");
			} else {
				final ItemData item = QuestCreator.inst().getGuiManager().getQuestItem(model, target, targetUser, customClickStartCause != null ? customClickStartCause : StartCause.GUI_CLICK, -1, true, showUnavailable, showCooldown, showCompleted);
				if (item == null) {
					continue;
				}
				// add item
				ClickeableItem clickeableItem = new ClickeableItem(item) {
					@Override
					public boolean onClick(final Player player, final ClickType clickType, final GUI gui, final int pageIndex) {
						// left-click, informations
						if (clickType.toString().contains("LEFT")) {
							QCLocale.MSG_QUESTCREATOR_QUESTINFO.send(player, "{name}", model.getName(target), "{description}", model.getDescription(target));
						}
						// right-click
						else if (clickType.toString().contains("RIGHT")) {
							if (item.getId().startsWith("quest_available_") && model.getCategory(target) != null && model.getCategory(target).getGuiRightClickStart(target)) {
								startQuest(model.getId(), target, player, customClickStartCause);
							} else if (item.getId().startsWith("quest_progress_") && model.getCategory(target) != null && model.getCategory(target).getGuiRightClickStop(target)) {
								stopQuest(model.getId(), target, player);
							}
						}
						return true;
					}
				};
				setRegularItem(clickeableItem);
			}
		}
	}

	public QcGUI(final QcGUISettings settings, final String fromGUIId, final Player target, final StartCause customClickStartCause, boolean showUnavailable, boolean showCooldown, boolean showCompleted) {
		super(QuestCreator.inst(), settings.getName(), settings.getSize(), 53, true, ClickTolerance.ONLY_TOP, QuestCreator.inst().getGuiManager().ITEM_PAGE_PREVIOUS, null/*TODO : add item page previous empty*/, QuestCreator.inst().getGuiManager().ITEM_PAGE_NEXT, null);

		// add content
		QCUser qcUser = QCUser.get(target);
		final List<QcGUIItem> priorityItems = new ArrayList<QcGUIItem>();
		Map<String, ClickeableItem> priorityItemsClick = new HashMap<String, ClickeableItem>();
		for (final QcGUIItem guiItem : settings.getContent()) {

			// link
			if (guiItem.getLink() != null) {
				setRegularItem(new ClickeableItem(guiItem.getItemData().cloneWithId(UUID.randomUUID().toString().split("-")[0] + "_link_" + guiItem.getLink())) {
					@Override
					public boolean onClick(final Player player, final ClickType clickType, final GUI gui, final int pageIndex) {
						QcGUI linkGUI = QuestCreator.inst().getGuiManager().getNewGUI(guiItem.getLink(), settings.getId(), player, customClickStartCause);
						if (linkGUI == null) {
							QuestCreator.inst().warning("Trying to open GUI " + guiItem.getLink() + " but doesn't exist (from gui " + settings.getId() + ")");
						} else {
							linkGUI.open(player, 0);
						}
						return true;
					}
				});
			}

			// quest
			else if (guiItem.getQuest() != null) {
				final Model model = QuestCreator.inst().getModelManager().getModel(guiItem.getQuest());
				if (model == null) {
					QuestCreator.inst().warning("Could not add item " + guiItem.getId() + " to GUI " + settings.getId() + " : quest " + guiItem.getQuest() + " doesn't exist");
				} else if (model.loadResult().getError() != null) {
					QuestCreator.inst().warning("Could not add item " + guiItem.getId() + " to GUI " + settings.getId() + " : quest " + guiItem.getQuest() + " was loaded with errors");
				} else if (model.getCategory(target) == null || model.getCategory(target).getActivator().getType().equals(ActivatorType.DISABLED)) {
					QuestCreator.inst().warning("Could not add item " + guiItem.getId() + " to GUI " + settings.getId() + " : quest " + guiItem.getQuest() + " is not enabled or has no category");
				} else {
					// get item
					int slot = guiItem.getItemData().getSlot() < 0 ? -1 : guiItem.getItemData().getSlot();
					final ItemData item = QuestCreator.inst().getGuiManager().getQuestItem(model, target, qcUser, customClickStartCause != null ? customClickStartCause : StartCause.GUI_CLICK, slot, false, showUnavailable, showCooldown, showCompleted);
					if (item == null) {
						continue;
					}
					// add item
					ClickeableItem clickeableItem = new ClickeableItem(item) {
						@Override
						public boolean onClick(final Player player, final ClickType clickType, final GUI gui, final int pageIndex) {
							// left-click, informations
							if (clickType.toString().contains("LEFT")) {
								QCLocale.MSG_QUESTCREATOR_QUESTINFO.send(player, "{name}", model.getName(target), "{description}", model.getDescription(target));
							}
							// right-click
							else if (clickType.toString().contains("RIGHT")) {
								if (item.getId().startsWith("quest_available_") && model.getCategory(target) != null && model.getCategory(target).getGuiRightClickStart(target)) {
									startQuest(model.getId(), target, player, customClickStartCause);
								} else if (item.getId().startsWith("quest_progress_") && model.getCategory(target) != null && model.getCategory(target).getGuiRightClickStop(target)) {
									stopQuest(model.getId(), target, player);
								}
							}
							return true;
						}
					};
					if (slot >= 0) {
						setRegularItem(clickeableItem);
					} else {
						priorityItems.add(guiItem);
						priorityItemsClick.put(guiItem.getId(), clickeableItem);
					}
				}
			}

			// quest group
			else if (guiItem.getQuestGroup() != null) {
				ItemData addItem = guiItem.getItemData();
				Model addModel = null;
				for (String questId : guiItem.getQuestGroup()) {
					Model model = QuestCreator.inst().getModelManager().getModel(questId);
					if (model == null) {
						QuestCreator.inst().warning("Adding item " + guiItem.getId() + " to GUI " + settings.getId() + " : quest " + questId + " doesn't exist, skipped it");
						continue;
					} else if (model.loadResult().getError() != null) {
						QuestCreator.inst().warning("Adding item " + guiItem.getId() + " to GUI " + settings.getId() + " : quest " + questId + " was loaded with errors, skipped it");
						continue;
					} else if (model.getCategory(target) == null || model.getCategory(target).getActivator().getType().equals(ActivatorType.DISABLED)) {
						QuestCreator.inst().warning("Adding item " + guiItem.getId() + " to GUI " + settings.getId() + " : quest " + questId + " is not enabled or has no category, skipped it");
						continue;
					} else {
						int slot = guiItem.getItemData().getSlot() < 0 ? -1 : guiItem.getItemData().getSlot();
						// completed
						int completions = qcUser.getQuestHistorySize(model.getId());
						Integer max = model.getMaxCompletions(target);
						if (max == null || (max > 0 && completions >= max)) {
							continue;// this quest is over
						}
						// get item
						addModel = model;
						addItem = QuestCreator.inst().getGuiManager().getQuestItem(model, target, qcUser, customClickStartCause != null ? customClickStartCause : StartCause.GUI_CLICK, slot, false, showUnavailable, showCooldown, showCompleted);
						if (addItem == null) {
							continue;
						}
						addItem.setSlot(slot);
						break;
					}
				}

				// add found item
				final ItemData item = addItem;
				final Model model = addModel;
				if (model != null && item != null) {
					ClickeableItem clickeableItem = new ClickeableItem(item) {
						@Override
						public boolean onClick(Player player, ClickType clickType, GUI gui, int pageIndex) {
							// left-click, informations
							if (clickType.toString().contains("LEFT")) {
								QCLocale.MSG_QUESTCREATOR_QUESTINFO.send(player, "{name}", model.getName(target), "{description}", model.getDescription(target));
							}
							// right-click
							else if (clickType.toString().contains("RIGHT")) {
								if (item.getId().startsWith("quest_available_") && model.getCategory(target) != null && model.getCategory(target).getGuiRightClickStart(target)) {
									startQuest(model.getId(), target, player, customClickStartCause);
								} else if (item.getId().startsWith("quest_progress_") && model.getCategory(target) != null && model.getCategory(target).getGuiRightClickStop(target)) {
									stopQuest(model.getId(), target, player);
								}
							}
							return true;
						}
					};
					if (item.getSlot() >= 0) {
						setRegularItem(clickeableItem);
					} else {
						priorityItems.add(guiItem);
						priorityItemsClick.put(guiItem.getId(), clickeableItem);
					}
				}
			}
			// commands
			else if (guiItem.getCommands() != null) {
				ItemData item = guiItem.getItemData().clone();
				item.setId("commands_" + guiItem.getId());
				setRegularItem(new ClickeableItem(item) {
					@Override
					public boolean onClick(final Player player, final ClickType clickType, final GUI gui, final int pageIndex) {
						player.closeInventory();// close before processing commands, because a command could open another GUI
						for (String command : guiItem.getCommands()) {
							Bukkit.dispatchCommand(player, command);
						}
						return true;
					}
				});
			}
		}

		// add priority items
		List<QcGUIItem> sorted = Utils.asSortedList(priorityItems, new Comparator<QcGUIItem>() {
			@Override
			public int compare(QcGUIItem o1, QcGUIItem o2) {
				int compare = Integer.compare(o1.getPriority(), o2.getPriority());
				return compare == 0 ? Integer.compare(priorityItems.indexOf(o1), priorityItems.indexOf(o2)) : compare;
			}
		});

		for (QcGUIItem item : sorted) {
			setRegularItem(priorityItemsClick.get(item.getId()));
		}

		// back arrow
		if (fromGUIId != null && QuestCreator.inst().getGuiManager().ITEM_BACK != null) {
			ItemData item;
			if (QuestCreator.inst().getGuiManager().ITEM_BACK.getSlot() > settings.getSize()) {
				item = QuestCreator.inst().getGuiManager().ITEM_BACK.clone();
				item.setSlot(getPages().size() > 1 ? settings.getSize() - 2 : settings.getSize() - 1);
			} else {
				item = QuestCreator.inst().getGuiManager().ITEM_BACK;
			}
			setPersistentItem(new ClickeableItem(item) {
				@Override
				public boolean onClick(Player player, ClickType clickType, GUI gui2, int pageIndex) {
					QcGUI gui = QuestCreator.inst().getGuiManager().getNewGUI(fromGUIId, null, target, customClickStartCause);
					if (gui == null) {
						QuestCreator.inst().messageError(player, "Could not find any gui with id '" + fromGUIId + "id'.");
						QuestCreator.inst().warning("Trying to open GUI " + fromGUIId + " but doesn't exist (from back item)");
					} else {
						gui.open(player);
					}
					return true;
				}
			});
			return;
		}

		// update
		if (getPages().isEmpty()) createPage();
	}

	private void startQuest(String modelId, Player target, Player whoClicked, StartCause customClickStartCause) {
		Model model = QuestCreator.inst().getModelManager().getModel(modelId);
		// unknown model
		if (model == null) {
			QuestCreator.inst().error("Couldn't start quest in GUI " + getName() + " for " + modelId + " (unknown model)");
			return;
		}
		// running
		Quest quest = QuestCreator.inst().getData().getQuests().getElement(new PCUser(target), modelId);
		if (quest != null) {
			QuestCreator.inst().error("Couldn't start quest in GUI " + getName() + " for " + modelId + " (already active)");
			return;
		}
		// no permission
		if (!QCPerm.QUESTCREATOR_GUI_START.has(target)) {
			//QuestCreator.inst().error("Couldn't start quest in GUI " + getName() + " for " + modelId + " (no permission)");
			return;
		}
		// start attempt
		if (QuestCreator.inst().getQuestManager().attemptQuestAwaiting(model, customClickStartCause != null ? customClickStartCause : StartCause.GUI_CLICK, target, null).equals(CheckResult.STARTED)) {
			whoClicked.closeInventory();
		}
	}

	private void stopQuest(String modelId, Player target, Player whoClicked) {
		Model model = QuestCreator.inst().getModelManager().getModel(modelId);
		// unknown model
		if (model == null) {
			QuestCreator.inst().error("Couldn't stop quest in GUI " + getName() + " for " + modelId + " (unknown model)");
			return;
		}
		// not running
		Quest quest = QuestCreator.inst().getData().getQuests().getElement(new PCUser(target), modelId);
		if (quest == null) {
			QuestCreator.inst().error("Couldn't stop quest in GUI " + getName() + " for " + modelId + " (not active)");
			return;
		}
		// no permission
		if (!QCPerm.QUESTCREATOR_GUI_STOP.has(target)) {
			//QuestCreator.inst().error("Couldn't stop quest in GUI " + getName() + " for " + modelId + " (no permission)");
			return;
		}
		// can't stop
		if (quest.isUser(new PCUser(whoClicked)) && !quest.getModel().getAllowStop(target) && !QCPerm.QUESTCREATOR_ADMIN.has(whoClicked)) {
			QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(whoClicked, "{quest}", quest.getModel().getName(target));
			return;
		}
		// cancel
		quest.stop(StopCause.GUI_CANCEL, false, false, true);
		whoClicked.closeInventory();
	}

}
