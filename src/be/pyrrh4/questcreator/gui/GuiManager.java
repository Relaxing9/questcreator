package be.pyrrh4.questcreator.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.gui.ItemData;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QCPerm;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.Model;
import be.pyrrh4.questcreator.model.category.Category;
import be.pyrrh4.questcreator.model.util.StartCause;
import be.pyrrh4.questcreator.quest.QuestManager.CheckResult;

public class GuiManager {

	// base
	public ItemData ITEM_PAGE_PREVIOUS = new ItemData("page_previous", 45, Mat.ARROW, 1, "§7Previous page", null);
	public ItemData ITEM_PAGE_NEXT = new ItemData("page_next", 53, Mat.ARROW, 1, "§7Next page", null);
	public ItemData ITEM_BACK = new ItemData("back_item", 52, Mat.ARROW, 1, "§7Back", null);

	private Map<String, QcGUISettings> guis = new HashMap<String, QcGUISettings>();

	public GuiManager() {
	}

	// methods
	public void reloadConfig() {
		// config
		YMLConfiguration config = QuestCreator.inst().getGuiConfiguration();

		// unregister all
		unregisterGUIs();

		// page items
		ITEM_PAGE_PREVIOUS = config.contains("previous_page_item") ? config.getItem("previous_page_item") : ITEM_PAGE_PREVIOUS;
		ITEM_PAGE_NEXT = config.contains("next_page_item") ? config.getItem("next_page_item") : ITEM_PAGE_NEXT;
		ITEM_BACK = config.contains("back_item") ? config.getItem("back_item") : null;
		if (ITEM_PAGE_PREVIOUS.getSlot() == -1) {
			ITEM_PAGE_PREVIOUS.setSlot(45);
		}
		if (ITEM_PAGE_NEXT.getSlot() == -1) {
			ITEM_PAGE_NEXT.setSlot(53);
		}
		if (ITEM_BACK != null && ITEM_BACK.getSlot() == -1) {
			ITEM_BACK.setSlot(52);
		}

		// load GUIs
		for (String guiId : config.getKeysForSection("guis", false)) {
			try {
				// disallowed name
				if (guiId.equalsIgnoreCase("active_quests")) {
					QuestCreator.inst().error("Could not load gui named " + guiId + " : id isn't allowed");
					continue;
				}
				// settings
				String name = config.getStringFormatted("guis." + guiId + ".name", "GUI " + guiId);
				int size = config.getInt("guis." + guiId + ".size", 54);
				List<QcGUIItem> content = new ArrayList<QcGUIItem>();
				// load content
				for (String itemId : config.getKeysForSection("guis." + guiId + ".content", false)) {
					try {
						String path = "guis." + guiId + ".content." + itemId;
						ItemData item = config.getItem(path);
						int priority = config.getInt(path + ".priority", -1);
						if (item == null) {
							item = new ItemData(itemId, config.getInt(path + ".slot", -1), -1, null);
						}
						if (config.contains(path + ".link")) {
							content.add(new QcGUIItem(itemId, item, priority, config.getString(path + ".link", null), null, null, null));
						} else if (config.contains(path + ".quest")) {
							content.add(new QcGUIItem(itemId, item, priority, null, config.getString(path + ".quest", null), null, null));
						} else if (config.contains(path + ".quest_group")) {
							content.add(new QcGUIItem(itemId, item, priority, null, null, config.getList(path + ".quest_group", null), null));
						} else if (config.contains(path + ".commands")) {
							content.add(new QcGUIItem(itemId, item, priority, null, null, null, config.getList(path + ".commands", null)));
						} else {
							content.add(new QcGUIItem(itemId, item));
						}
					} catch (Throwable exception) {
						QuestCreator.inst().error("Could not load item named " + itemId + " for GUI " + guiId + " :");
						exception.printStackTrace();
					}
				}
				registerGUI(guiId, name, size, content);
				QuestCreator.inst().success("Loaded GUI " + guiId + " (size : " + size + ", items : " + content.size() + ")");
			} catch (Throwable exception) {
				exception.printStackTrace();
				QuestCreator.inst().error("Could not load gui named " + guiId + " (unknown error)");
			}
		}
	}

	public void registerGUI(String id, String name, int size, List<QcGUIItem> content) {
		guis.put(id, new QcGUISettings(id, name, size, content));
	}

	public QcGUI getNewGUI(String id, final String fromGUIId, Player player, final StartCause customClickStartCause) {
		// active_quests
		if (id.equalsIgnoreCase("active_quests")) {
			List<QcGUIItem> content = new ArrayList<QcGUIItem>();
			for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new PCUser(player))) {
				content.add(new QcGUIItem("quest_" + quest.getModel().getId(), new ItemData("quest_" + quest.getModel().getId(), -1, -1, null), -1, null, quest.getModel().getId(), null, null));
			}
			QcGUISettings settings = new QcGUISettings(id, QCLocale.GUI_QUESTCREATOR_EDITORACTIVEQUESTSNAME.getLine(), Utils.getInventorySize(content.size()), content);
			return new QcGUI(settings, fromGUIId, player, customClickStartCause, false, false, false);
		}
		// category
		if (id.toLowerCase().startsWith("npc_category_") || id.toLowerCase().startsWith("category_")) {
			Category category = QuestCreator.inst().getModelManager().getCategory(id.startsWith("npc_category_") ?
					"compact_npc_" + id.substring("npc_category_".length()) : id.substring("category_".length()));
			if (category == null) {
				return null;
			}
			return new QcGUI(fromGUIId, player, category, customClickStartCause);
		}
		// other
		return guis.containsKey(id) ? new QcGUI(guis.get(id), fromGUIId, player, customClickStartCause, true, true, true) : null;
	}

	public void unregisterGUIs() {
		guis.clear();
	}

	// static methods
	public ItemData getQuestItem(Model model, Player target, QCUser user, StartCause startCause, int slot, boolean forCategoryMenu, boolean showUnavailable, boolean showCooldown, boolean showCompleted) {
		// completed
		int completions = user.getQuestHistorySize(model.getId());
		Integer max = model.getMaxCompletions(target);
		if (max != null && max > 0 && completions >= max) {
			if (!showCompleted) return null;
			ItemData item = model.getItem(target, "item_completed", QCPerm.QUESTCREATOR_GUI_SEE_COMPLETED);
			return item == null ? null : new ItemData("quest_" + model.getId(), slot < 0 ? item.getSlot() : slot, item.getChance(), item.getItemStack("{name}", model.getName(target), "{description}", model.getDescription(target), "{completions}", "" + completions, "{completed}", "" + completions, "{plural}", (completions > 1 ? "s" : "")));
		}
		// cooldown
		else if (!user.isCooldownOver(model.getId())) {
			if (!showCooldown) return null;
			ItemData item = model.getItem(target, "item_cooldown", QCPerm.QUESTCREATOR_GUI_SEE_COOLDOWN);
			return item == null ? null : new ItemData("quest_cooldown_" + model.getId(), slot < 0 ? item.getSlot() : slot, item.getChance(), item.getItemStack("{name}", model.getName(target), "{description}", model.getDescription(target), "{completions}", "" + completions, "{completed}", "" + completions, "{plural}", Utils.getPlural(completions), "{cooldown}", Utils.formatDurationMillis(user.getRemainingCooldown(model.getId()))));
		}
		// progress
		else if (QuestCreator.inst().getData().getQuests().has(new PCUser(target), model.getId())) {
			Quest quest = QuestCreator.inst().getData().getQuests().getElement(new PCUser(target), model.getId());
			ItemData item = model.getItem(target, "item_progress", QCPerm.QUESTCREATOR_GUI_SEE_PROGRESS);
			return item == null ? null : new ItemData("quest_progress_" + model.getId(), slot < 0 ? item.getSlot() : slot, item.getChance(), item.getItemStack("{name}", model.getName(target), "{description}", model.getDescription(target), "{detailed_progression}", quest.getDetailedProgression(false, false)));
		}
		// other
		else {
			// unavailable
			CheckResult result = QuestCreator.inst().getQuestManager().checkPreconditions(model, startCause, target.getPlayer(), new ArrayList<Player>(), false);
			if (!result.isValid()) {
				// don't show unavailable
				if (!showUnavailable) {
					return null;
				}
				// get item
				ItemData item = model.getItem(target, "item_unavailable", QCPerm.QUESTCREATOR_GUI_SEE_UNAVAILABLE);
				if (item == null) return null;
				List<String> detailedErrors;
				if (result.equals(CheckResult.PREVIOUS_NOT_COMPLETED)) {
					detailedErrors = QCLocale.MSG_QUESTCREATOR_PREVIOUSNOTCOMPLETED.getLines();
				} else {
					detailedErrors = model.getStartConditionsErrors(target.getPlayer(), new ArrayList<Player>());
				}
				return new ItemData("quest_unavailable_" + model.getId(), slot < 0 ? item.getSlot() : slot, item.getChance(), item.getItemStack("{name}", model.getName(target), "{description}", model.getDescription(target), "{detailed_errors}", detailedErrors));
			}
			// available
			else {
				ItemData item = forCategoryMenu ? model.getItem(target, "item_available_category", QCPerm.QUESTCREATOR_GUI_SEE_AVAILABLE) : null;
				if (item == null) item = model.getItem(target, "item_available", QCPerm.QUESTCREATOR_GUI_SEE_AVAILABLE);
				return item == null ? null : new ItemData("quest_available_" + model.getId(), slot < 0 ? item.getSlot() : slot, item.getChance(), item.getItemStack("{name}", model.getName(target), "{description}", model.getDescription(target), "{completions}", "" + completions, "{completed}", "" + completions, "{plural}", (completions > 1 ? "s" : "")));
			}
		}
	}

}
