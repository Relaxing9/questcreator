package com.guillaumevdn.questcreator.integration.citizens;

import java.util.List;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import com.guillaumevdn.gcore.lib.gui.FilledGUI;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.StopCause;
import com.guillaumevdn.questcreator.module.activator.PlayerStatus;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorCitizensNPC;
import com.guillaumevdn.questcreator.module.gui.ConfirmGUI;
import com.guillaumevdn.questcreator.module.gui.PostFillCallback;
import com.guillaumevdn.questcreator.module.gui.QGui;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.module.quest.Quest.ProgressResult;
import com.guillaumevdn.questcreator.module.quest.QuestManager.PlayerEventCheckCallback;
import com.guillaumevdn.questcreator.util.ClickType;

import net.citizensnpcs.api.event.NPCClickEvent;
import net.citizensnpcs.api.event.NPCDeathEvent;
import net.citizensnpcs.api.event.NPCLeftClickEvent;
import net.citizensnpcs.api.event.NPCRightClickEvent;

public class EventsCitizens implements Listener {

	public static long lastNpcDeathEvent = 0L;

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(NPCDeathEvent event) {
		Entity npc = event.getNPC().getEntity();
		if (npc instanceof LivingEntity) {
			lastNpcDeathEvent = System.currentTimeMillis();
			if (Utils.instanceOf(((LivingEntity) npc).getKiller(), Player.class)) {
				QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, (Player) ((LivingEntity) npc).getKiller(), null);
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(NPCRightClickEvent event) {
		npcClickEvent(event, ClickType.RIGHT_CLICK);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(NPCLeftClickEvent event) {
		npcClickEvent(event, ClickType.LEFT_CLICK);
	}

	private void npcClickEvent(final NPCClickEvent event, final ClickType clickType) {
		// update quests
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getClicker(), new PlayerEventCheckCallback() {
			@Override
			public void directEventCallback(List<Quest> progressedDueToEvent) {
				if (progressedDueToEvent.isEmpty()) {
					// an activator is linked to this NPC
					final Player player = event.getClicker();
					final NpcData npc = QuestCreator.inst().getIntegrationCitizens().getNpc(event.getNPC());
					if (npc == null) return;
					for (final ActivatorCitizensNPC activator : QuestCreator.inst().getModuleManager().getActivators(ActivatorCitizensNPC.class).values()) {
						if (activator.getLastData().getLastError() != null) continue;
						if (activator.getNpcId(player) != npc.getId()) continue;
						if (!clickType.equals(activator.getInteractionClick(player))) return;
						// found our npc and click type is correct ; cancel event since no quest was progressed
						event.setCancelled(true);
						// sneak, cancel quest
						final PlayerStatus status = activator.getStatus(player);
						if (player.isSneaking() && activator.getSneakClickCancel(player) && !status.getProgress().isEmpty()) {
							List<Quest> active = Utils.asSortedList(status.getProgress(), QuestCreator.QUEST_START_DATE_SORTER);
							final Quest toStop = active.get(0);
							new ConfirmGUI("item_confirm_cancelquest", "{quest}", toStop.getModel().getName(player)) {
								@Override
								protected void onConfirm() {
									// can't stop
									Player leader = toStop.getLeader().toPlayer();
									if (toStop.getModel().getAllowStop(leader) ? false : !QCPerm.QUESTCREATOR_ADMIN.has(player)) {
										QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(player, "{quest}", toStop.getModel().getName(leader));
										return;
									}
									// stop
									toStop.stop(StopCause.NPC_CANCEL, false, false, true);
								}
								@Override
								protected void onCancel() {
								}
							}.openOrConfirm(player, "enabled_for_quest_cancel");
						}
						// not cancelling
						else {
							// custom GUI
							QGui customGUI = QuestCreator.inst().getModuleManager().getGui(activator.getCustomGUI(player));
							if (customGUI != null) {
								customGUI.build(player, StartCause.NPC_INTERACT).open(player);
							}
							// no custom GUI, build one
							else {
								ClickType clickTypeInfo = activator.getGuiClickTypeInfo(player);
								ClickType clickTypeStart = activator.getGuiClickTypeStart(player);
								ClickType clickTypeStop = activator.getGuiClickTypeStop(player);
								boolean showQuestAvailable = activator.getGuiShowQuestAvailable(player);
								boolean showQuestProgress = activator.getGuiShowQuestProgress(player);
								boolean showQuestCooldown = activator.getGuiShowQuestCooldown(player);
								boolean showQuestCompleted = activator.getGuiShowQuestCompleted(player);
								boolean showQuestUnavailable = activator.getGuiShowQuestUnavailable(player);
								QGui.buildStatus(player, status, StartCause.NPC_INTERACT, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable, new PostFillCallback() {
									@Override
									public boolean postFill(FilledGUI gui) {
										// enough quests, confirm open
										if (gui.getRegularItems().size() >= activator.getMinQuestsForGui(player)) {
											return true;
										}
										// start first available
										if (!status.getAvailable().isEmpty()) {
											QuestCreator.inst().getQuestManager().startOrAwait(status.getAvailable().get(0), StartCause.NPC_INTERACT, player, Utils.asList(player), false, false, true, true, false, true, true, true, true, true, true, true, true, true, true, true, true);
										}
										// don't open
										return false;
									}
								})
								// try to open it, call the above method
								.open(player);
							}
						}
						// done
						return;
					}					
				}
			}
			@Override
			public void questCallback(Quest quest, ProgressResult result) {
				// osef
			}
		});
	}

}
