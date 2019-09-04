package com.guillaumevdn.questcreator.listeners;

import java.util.Iterator;
import java.util.List;

import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerBedLeaveEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.event.PlayerFireBlockEvent;
import com.guillaumevdn.gcore.lib.event.PlayerKillEvent;
import com.guillaumevdn.gcore.lib.event.PlayerSpawnedMobEvent;
import com.guillaumevdn.gcore.lib.gui.FilledGUI;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.integration.citizens.EventsCitizens;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.StopCause;
import com.guillaumevdn.questcreator.module.activator.PlayerStatus;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorBlock;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorEntity;
import com.guillaumevdn.questcreator.module.activator.type.ActivatorPreciseEntity;
import com.guillaumevdn.questcreator.module.gui.ConfirmGUI;
import com.guillaumevdn.questcreator.module.gui.PostFillCallback;
import com.guillaumevdn.questcreator.module.gui.QGui;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.module.quest.Quest.ProgressResult;
import com.guillaumevdn.questcreator.module.quest.QuestManager.PlayerEventCheckCallback;
import com.guillaumevdn.questcreator.util.ClickType;

public class PlayerEvents implements Listener {

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerSpawnedMobEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(PlayerToggleFlightEvent event) {
		// camera mode settings
		Player player = event.getPlayer();
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(player))) {
			if (quest.isCameraMode()) {
				if (!event.isFlying()) {
					event.setCancelled(true);
				}
				break;
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerMoveEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(final PlayerDeathEvent event) {
		// linked quest item
		if (!event.getKeepInventory()) {
			Player player = event.getEntity();
			Iterator<ItemStack> iterator = event.getDrops().iterator();
			while (iterator.hasNext()) {
				ItemStack item = iterator.next();
				for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(player))) {
					if (quest.isItemLinked(item)) {
						iterator.remove();
						QuestCreator.inst().getData().getBoard().addRespawnGive(player, item);
					}
				}
			}
		}
		// delay progress because of the Citizens bug ; it's not a cancellable event so luckily don't even have to care about that
		new BukkitRunnable() {
			@Override
			public void run() {
				// Citizens event
				if (QuestCreator.inst().getIntegrationCitizens() != null && System.currentTimeMillis() - EventsCitizens.lastNpcDeathEvent < 150L) {
					return;
				}
				// progress quests
				QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getEntity(), null);
			}
		}.runTaskLater(QuestCreator.inst(), 2L);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerFireBlockEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerToggleSneakEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerKillEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerRespawnEvent event) {
		// give items on respawn
		Player player = event.getPlayer();
		List<String> list = QuestCreator.inst().getData().getBoard().getRespawnGive(player);
		if (!list.isEmpty()) {
			for (String serialized : list) {
				ItemStack item = Utils.unserializeItem(serialized);
				if (item != null) {
					if (player.getInventory().firstEmpty() == -1) {
						player.getWorld().dropItem(player.getEyeLocation(), item);
					} else {
						player.getInventory().addItem(item);
					}
				}
			}
			player.updateInventory();
			QuestCreator.inst().getData().getBoard().clearRespawnGive(player);
		}
		// respawn object
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(final PlayerCommandPreprocessEvent event) {
		// disallowed command
		String command = event.getMessage();
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(event.getPlayer()))) {
			if (!quest.getModel().isCommandAllowed(command, quest.getLeader().toPlayer())) {
				event.setCancelled(true);
				return;
			}
		}
		// check quests
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), new PlayerEventCheckCallback() {
			@Override
			public void directEventCallback(List<Quest> progressedDueToEvent) {
				if (progressedDueToEvent.isEmpty()) {
					QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(new AsyncPlayerChatEvent(event.isAsynchronous(), event.getPlayer(), event.getMessage(), event.getRecipients()), event.getPlayer(), null);
				}
			}
			@Override
			public void questCallback(Quest quest, ProgressResult result) {
			}
		});
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(final AsyncPlayerChatEvent event) {
		// remove recipients that have quests from the chat message
		try {
			Iterator<Player> iterator = event.getRecipients().iterator();
			while (iterator.hasNext()) {
				UserInfo user = new UserInfo(iterator.next());
				for (Quest quest : QuestCreator.inst().getData().getQuests().getAll().values()) {// it's better to just check all the quests here because only one with "hide chat" is needed to remove the recipient
					if (quest.isUser(user) && quest.mustHideChat(user)) {
						iterator.remove();
						break;
					}
				}
			}
		} catch (UnsupportedOperationException ignored) {}
		// progress quests
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerInteractEntityEvent event) {
		if (event.getRightClicked() == null) return;
		// an activator is linked to this NPC
		final Player player = event.getPlayer();
		final Entity entity = event.getRightClicked();
		for (final ActivatorEntity activator : QuestCreator.inst().getModuleManager().getActivators(ActivatorEntity.class).values()) {
			if (activator.getLastData().getLastError() != null) continue;
			if (!activator.getName(player).equals(entity.getCustomName())) continue;
			// found our entity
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
						if (!toStop.getModel().getAllowStop(leader) && !QCPerm.QUESTCREATOR_ADMIN.has(player)) {
							QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(player, "{quest}", toStop.getModel().getName(leader));
							return;
						}
						// stop
						toStop.stop(StopCause.ENTITY_CANCEL, false, false, true);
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
					customGUI.build(player, StartCause.ENTITY_INTERACT).open(player);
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
					QGui.buildStatus(player, status, StartCause.ENTITY_INTERACT, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable, new PostFillCallback() {
						@Override
						public boolean postFill(FilledGUI gui) {
							// enough quests, confirm open
							if (gui.getRegularItems().size() >= activator.getMinQuestsForGui(player)) {
								return true;
							}
							// start first available
							if (!status.getAvailable().isEmpty()) {
								QuestCreator.inst().getQuestManager().startOrAwait(status.getAvailable().get(0), StartCause.ENTITY_INTERACT, player, Utils.asList(player), false, false, true, true, false, true, true, true, true, true, true, true, true, true, true, true, true);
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
		for (final ActivatorPreciseEntity activator : QuestCreator.inst().getModuleManager().getActivators(ActivatorPreciseEntity.class).values()) {
			if (activator.getLastData().getLastError() != null) continue;
			if (!activator.getUUID(player).equals(entity.getUniqueId())) continue;
			// found our entity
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
						if (!toStop.getModel().getAllowStop(leader) && !QCPerm.QUESTCREATOR_ADMIN.has(player)) {
							QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(player, "{quest}", toStop.getModel().getName(leader));
							return;
						}
						// stop
						toStop.stop(StopCause.ENTITY_CANCEL, false, false, true);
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
					customGUI.build(player, StartCause.ENTITY_INTERACT).open(player);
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
					QGui.buildStatus(player, status, StartCause.ENTITY_INTERACT, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable, new PostFillCallback() {
						@Override
						public boolean postFill(FilledGUI gui) {
							// enough quests, confirm open
							if (gui.getRegularItems().size() >= activator.getMinQuestsForGui(player)) {
								return true;
							}
							// start first available
							if (!status.getAvailable().isEmpty()) {
								QuestCreator.inst().getQuestManager().startOrAwait(status.getAvailable().get(0), StartCause.ENTITY_INTERACT, player, Utils.asList(player), false, false, true, true, false, true, true, true, true, true, true, true, true, true, true, true, true);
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
		// progress quests
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	private long lastInteractEvent = 0L;
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(final PlayerInteractEvent event) {
		// check when the last event was, because sometimes the event is thrown twice
		if (System.currentTimeMillis() - lastInteractEvent < 50L) {
			return;
		}
		lastInteractEvent = System.currentTimeMillis();

		// quest journal
		if (QuestCreator.inst().getJournalUtils().isJournal(event.getItem())) {
			event.setCancelled(true);
			return;
		}

		// update quests
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), new PlayerEventCheckCallback() {
			@Override
			public void directEventCallback(List<Quest> progressedDueToEvent) {
				// an activator is activated by this block
				if (event.getClickedBlock() != null) {
					final Player player = event.getPlayer();
					final Block block = event.getClickedBlock();
					final ClickType clickType = event.getAction().toString().contains("RIGHT") ? ClickType.RIGHT_CLICK : ClickType.LEFT_CLICK;
					for (final ActivatorBlock activator : QuestCreator.inst().getModuleManager().getActivators(ActivatorBlock.class).values()) {
						if (activator.getLastData().getLastError() != null) continue;
						if (!Utils.coordsEquals(activator.getBlock(player), block.getLocation())) continue;
						if (!clickType.equals(activator.getInteractionClick(player))) return;
						// found our entity and click type is correct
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
									if (!toStop.getModel().getAllowStop(leader) && !QCPerm.QUESTCREATOR_ADMIN.has(player)) {
										QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(player, "{quest}", toStop.getModel().getName(leader));
										return;
									}
									// stop
									toStop.stop(StopCause.BLOCK_CANCEL, false, false, true);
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
								customGUI.build(player, StartCause.BLOCK_INTERACT).open(player);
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
								QGui.buildStatus(player, status, StartCause.BLOCK_INTERACT, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable, showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable, new PostFillCallback() {
									@Override
									public boolean postFill(FilledGUI gui) {
										// enough quests, confirm open
										if (gui.getRegularItems().size() >= activator.getMinQuestsForGui(player)) {
											return true;
										}
										// start first available
										if (!status.getAvailable().isEmpty()) {
											QuestCreator.inst().getQuestManager().startOrAwait(status.getAvailable().get(0), StartCause.BLOCK_INTERACT, player, Utils.asList(player), false, false, true, true, false, true, true, true, true, true, true, true, true, true, true, true, true);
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

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(InventoryClickEvent event) {
		// invalid inventory
		if (event.getClickedInventory() == null) {
			return;
		}

		// quest journal
		if (QuestCreator.inst().getJournalUtils().isJournal(event.getCurrentItem())) {
			event.setCancelled(true);
			return;
		}

		// linked quest item
		// TODO : add an option that allows the item to be moved if there's a certain quest object active ?
		Player player = (Player) event.getWhoClicked();
		List<Quest> quests = QuestCreator.inst().getData().getQuests().getElements(new UserInfo(player));
		ItemStack currentItem = event.getCurrentItem(), cursor = event.getCursor();
		boolean currentLinked = isLinked(quests, currentItem), cursorLinked = isLinked(quests, cursor);
		// clicked on bottom
		if (event.getClickedInventory().equals(event.getView().getBottomInventory())) {
			// linked item
			if (currentLinked || cursorLinked) {
				// disallowed click type
				if (!((event.getAction().toString().contains("PICKUP") || event.getAction().toString().contains("PLACE") || event.getAction().toString().contains("SWAP"))
						&& event.getClick().equals(org.bukkit.event.inventory.ClickType.LEFT))) {
					event.setCancelled(true);
					player.updateInventory();
					QCLocale.MSG_QUESTCREATOR_CANTABANDONITEM.send(player);
				}
			}
		}
		// clicked on top
		else {
			// taking back a linked item
			if ((Mat.fromItem(cursor).isAir() && currentLinked)) {
				// disallowed click type
				if (!((event.getAction().toString().contains("PICKUP") || event.getAction().toString().contains("PLACE") || event.getAction().toString().contains("SWAP"))
						&& event.getClick().equals(org.bukkit.event.inventory.ClickType.LEFT))) {
					event.setCancelled(true);
					player.updateInventory();
					QCLocale.MSG_QUESTCREATOR_CANTABANDONITEM.send(player);
				}
			}
			// prevent
			else if (currentLinked || cursorLinked) {
				event.setCancelled(true);
				player.updateInventory();
				QCLocale.MSG_QUESTCREATOR_CANTABANDONITEM.send(player);
			}
		}

		/*
		Bugs if you have the quest item on cursor, click on top inventory then click really fast in ANY inventory (bottom/top) with the cursor :
		Only throws one event, the second one, click below : bottomClick true, action NOTHING, click LEFT, cancelled false
		 */
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void eventMonitor(InventoryClickEvent event) {
		if (Utils.instanceOf(event.getWhoClicked(), Player.class)) {
			QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, (Player) event.getWhoClicked(), null);
		}
	}

	private boolean isLinked(List<Quest> quests, ItemStack item) {
		if (!Mat.fromItem(item).isAir()) {
			for (Quest quest : quests) {
				if (quest.isItemLinked(item)) {
					return true;
				}
			}
		}
		return false;
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerBedEnterEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerBedLeaveEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerBucketFillEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerExpChangeEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerFishEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerShearEntityEvent event) {
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
	}

}
