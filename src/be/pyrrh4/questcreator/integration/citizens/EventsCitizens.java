package be.pyrrh4.questcreator.integration.citizens;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.gui.GUI;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.gui.ConfirmGUI;
import be.pyrrh4.questcreator.model.Model;
import be.pyrrh4.questcreator.model.category.Category;
import be.pyrrh4.questcreator.model.category.PlayerStatus;
import be.pyrrh4.questcreator.model.category.activator.type.ActivatorNPC;
import be.pyrrh4.questcreator.model.util.StartCause;
import be.pyrrh4.questcreator.model.util.StopCause;
import be.pyrrh4.questcreator.util.ClickType;
import net.citizensnpcs.api.event.NPCClickEvent;
import net.citizensnpcs.api.event.NPCDeathEvent;
import net.citizensnpcs.api.event.NPCLeftClickEvent;
import net.citizensnpcs.api.event.NPCRightClickEvent;

public class EventsCitizens implements Listener {

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(NPCDeathEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(NPCRightClickEvent event) {
		npcClickEvent(event, ClickType.RIGHT_CLICK);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(NPCLeftClickEvent event) {
		npcClickEvent(event, ClickType.LEFT_CLICK);
	}

	private void npcClickEvent(NPCClickEvent event, ClickType clickType) {
		// update quests
		if (QuestCreator.inst().getQuestManager().check(event)) {
			return;
		}

		// a category is activated by this NPC
		final Player player = event.getClicker();
		final NpcData npc = QuestCreator.inst().getIntegrationCitizens().getNpc(event.getNPC());
		for (final Category category : QuestCreator.inst().getModelManager().getCategories().values()) {
			if (category.loadResult().getError() != null) {
				continue;
			}
			if (category.getActivator() instanceof ActivatorNPC) {
				ActivatorNPC activator = (ActivatorNPC) category.getActivator();
				Integer id = activator.getSetting("id", SettingInteger.class).getParsed(player);
				ClickType startClickType = (ClickType) activator.getSetting("start_click_type", SettingEnum.class).getParsed(player);
				if (id == null || startClickType == null) {
					return;
				}
				if (npc.getId() == id && clickType.equals(startClickType)) {
					// sneak, attempt to cancel
					Boolean cancelOnSneakClick = activator.getSetting("sneak_click_cancel", SettingBoolean.class).getParsed(player);
					if (player.isSneaking() && (cancelOnSneakClick == null ? false : cancelOnSneakClick)) {
						new ConfirmGUI("confirm_gui_quest_cancel") {
							@Override
							protected void onConfirm() {
								for (Quest quest : Utils.asList(QuestCreator.inst().getData().getQuests().getElements(new PCUser(player)))) {
									if (Utils.containsIgnoreCase(category.getQuestList(player), (quest.getModel().getId()))) {
										quest.stop(StopCause.NPC_CANCEL, false, false, true);
									}
								}
							}
						}.open(player);
					}
					// start quest
					PlayerStatus status = category.getStatusFor(player, StartCause.NPC_INTERACT);
					if (status.getAvailable().isEmpty() && !((!status.getInCooldown().isEmpty() && category.getGuiShowCooldown(player)) || (!status.getCompleted().isEmpty() && category.getGuiShowCompleted(player)))) {
						if (!status.getInCooldown().isEmpty()) {
							Model model = status.getInCooldown().keySet().iterator().next();
							QCLocale.MSG_QUESTCREATOR_QUESTCOOLDOWN.send(player, "{time}", Utils.formatDurationMillis(status.getInCooldown().get(model)), "{quest}", model.getName(player));
							return;
						}
					} else if (status.getAvailable().size() == 1 && !activator.getSetting("selection_gui_when_one_quest", SettingBoolean.class).getParsed(player)) {
						QuestCreator.inst().getQuestManager().attemptQuestAwaiting(status.getAvailable().get(0), StartCause.NPC_INTERACT, player, null);
						return;
					} else {
						GUI gui = QuestCreator.inst().getGuiManager().getNewGUI("category_" + category.getId(), null, player, StartCause.NPC_INTERACT);
						if (gui == null) {
							QuestCreator.inst().messageError(player, "Couldn't create GUI with id <category_" + category.getId() + ">.");
						} else {
							gui.open(player);
						}
						return;
					}
				}
			}
		}
	}

}
