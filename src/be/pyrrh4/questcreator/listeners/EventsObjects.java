package be.pyrrh4.questcreator.listeners;

import java.util.Iterator;
import java.util.List;

import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.EntityBlockFormEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPortalEnterEvent;
import org.bukkit.event.entity.EntityPortalExitEvent;
import org.bukkit.event.entity.EntityTameEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.ExpBottleEvent;
import org.bukkit.event.entity.HorseJumpEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.inventory.FurnaceExtractEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerBedLeaveEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.event.world.StructureGrowEvent;
import org.bukkit.inventory.ItemStack;
import org.spigotmc.event.entity.EntityDismountEvent;
import org.spigotmc.event.entity.EntityMountEvent;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.event.PlayerCraftedItemEvent;
import be.pyrrh4.pyrcore.lib.event.PlayerFireBlockEvent;
import be.pyrrh4.pyrcore.lib.event.PlayerKillEvent;
import be.pyrrh4.pyrcore.lib.event.PlayerSpawnedMobEvent;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QCPerm;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.api.QuestDivergeEvent;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.StartCause;
import be.pyrrh4.questcreator.module.StopCause;
import be.pyrrh4.questcreator.module.activator.PlayerStatus;
import be.pyrrh4.questcreator.module.activator.type.ActivatorBlock;
import be.pyrrh4.questcreator.module.activator.type.ActivatorEntity;
import be.pyrrh4.questcreator.module.activator.type.ActivatorPreciseEntity;
import be.pyrrh4.questcreator.module.gui.ConfirmGUI;
import be.pyrrh4.questcreator.module.gui.QGui;
import be.pyrrh4.questcreator.util.ClickType;

public class EventsObjects implements Listener {

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(StructureGrowEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerSpawnedMobEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void event(PlayerToggleFlightEvent event) {
		// camera mode settings
		Player player = event.getPlayer();
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new PCUser(player))) {
			if (quest.isCameraMode()) {
				if (!event.isFlying()) {
					event.setCancelled(true);
				}
				break;
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerMoveEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	// journal
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerPickupItemEvent event) {
		if (QuestCreator.inst().getJournalUtils().isJournal(event.getItem().getItemStack())) {
			event.setCancelled(true);
			event.getItem().remove();
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void eventMonitor(PlayerPickupItemEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerDropItemEvent event) {
		// quest journal
		if (QuestCreator.inst().getJournalUtils().isJournal(event.getItemDrop().getItemStack())) {
			event.setCancelled(true);
			return;
		}

		// linked quest item
		// TODO : add an option that allows the item to be dropped if there's a certain quest object active ?
		Player player = event.getPlayer();
		ItemStack item = event.getItemDrop().getItemStack();
		for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new PCUser(player))) {
			if (quest.isItemLinked(item)) {
				event.setCancelled(true);
				player.updateInventory();
				QCLocale.MSG_QUESTCREATOR_CANTABANDONITEM.send(player);
				return;
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void eventMonitor(PlayerDropItemEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void event(PlayerCraftedItemEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(EnchantItemEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(FurnaceExtractEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerItemConsumeEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerToggleSneakEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(EntityBlockFormEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(EntityPortalEnterEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(EntityPortalExitEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(BlockPlaceEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(BlockBreakEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerFireBlockEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(EntityDeathEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerDeathEvent event) {
		// linked quest item
		if (!event.getKeepInventory()) {
			Player player = event.getEntity();
			Iterator<ItemStack> iterator = event.getDrops().iterator();
			while (iterator.hasNext()) {
				ItemStack item = iterator.next();
				for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new PCUser(player))) {
					if (quest.isItemLinked(item)) {
						iterator.remove();
						QuestCreator.inst().getData().getBoard().addRespawnGive(player, item);
					}
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void eventMonitor(PlayerDeathEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerKillEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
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
		// TODO : respawn object
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(EntityMountEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(EntityDismountEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(EntityTameEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerCommandPreprocessEvent event) {
		if (!QuestCreator.inst().getQuestManager().check(event)) {
			QuestCreator.inst().getQuestManager().check(new AsyncPlayerChatEvent(event.isAsynchronous(), event.getPlayer(), event.getMessage(), event.getRecipients()));
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(AsyncPlayerChatEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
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
			if (player.isSneaking() && activator.getSneakClickCancel(player)) {
				new ConfirmGUI("confirm_gui_quest_cancel") {
					@Override
					protected void onConfirm() {
						PlayerStatus status = activator.getStatus(player, StartCause.ENTITY_INTERACT);
						for (Quest quest : status.getProgress()) {
							// can't stop
							Player leader = quest.getLeader().getPlayer();
							if (!quest.getModel().getAllowStop(leader) && !QCPerm.QUESTCREATOR_ADMIN.has(player)) {
								QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(player, "{quest}", quest.getModel().getName(leader));
								return;
							}
							// stop
							quest.stop(StopCause.ENTITY_CANCEL, false, false, true);
						}
					}
				}.open(player);
			}
			// not cancelling
			else {
				// open GUI
				PlayerStatus status = activator.getStatus(player, StartCause.ENTITY_INTERACT);
				if (status.getAll().size() >= activator.getMinQuestsForGui(player)) {
					ClickType clickTypeInfo = activator.getGuiClickTypeInfo(player);
					ClickType clickTypeStart = activator.getGuiClickTypeStart(player);
					ClickType clickTypeStop = activator.getGuiClickTypeStop(player);
					boolean showQuestAvailable = activator.getGuiShowQuestAvailable(player);
					boolean showQuestProgress = activator.getGuiShowQuestProgress(player);
					boolean showQuestCooldown = activator.getGuiShowQuestCooldown(player);
					boolean showQuestCompleted = activator.getGuiShowQuestCompleted(player);
					boolean showQuestUnavailable = activator.getGuiShowQuestUnavailable(player);
					QGui.buildStatus(player, status, StartCause.ENTITY_INTERACT, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable,
							showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable).open(player);
				}
				// start first available
				else if (!status.getAvailable().isEmpty()) {
					QuestCreator.inst().getQuestManager().attemptQuestAwaiting(status.getAvailable().get(0), StartCause.ENTITY_INTERACT, player, null);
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
			if (player.isSneaking() && activator.getSneakClickCancel(player)) {
				new ConfirmGUI("confirm_gui_quest_cancel") {
					@Override
					protected void onConfirm() {
						PlayerStatus status = activator.getStatus(player, StartCause.ENTITY_INTERACT);
						for (Quest quest : status.getProgress()) {
							// can't stop
							Player leader = quest.getLeader().getPlayer();
							if (!quest.getModel().getAllowStop(leader) && !QCPerm.QUESTCREATOR_ADMIN.has(player)) {
								QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(player, "{quest}", quest.getModel().getName(leader));
								return;
							}
							// stop
							quest.stop(StopCause.ENTITY_CANCEL, false, false, true);
						}
					}
				}.open(player);
			}
			// not cancelling
			else {
				// open GUI
				PlayerStatus status = activator.getStatus(player, StartCause.ENTITY_INTERACT);
				if (status.getAll().size() >= activator.getMinQuestsForGui(player)) {
					ClickType clickTypeInfo = activator.getGuiClickTypeInfo(player);
					ClickType clickTypeStart = activator.getGuiClickTypeStart(player);
					ClickType clickTypeStop = activator.getGuiClickTypeStop(player);
					boolean showQuestAvailable = activator.getGuiShowQuestAvailable(player);
					boolean showQuestProgress = activator.getGuiShowQuestProgress(player);
					boolean showQuestCooldown = activator.getGuiShowQuestCooldown(player);
					boolean showQuestCompleted = activator.getGuiShowQuestCompleted(player);
					boolean showQuestUnavailable = activator.getGuiShowQuestUnavailable(player);
					QGui.buildStatus(player, status, StartCause.ENTITY_INTERACT, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable,
							showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable).open(player);
				}
				// start first available
				else if (!status.getAvailable().isEmpty()) {
					QuestCreator.inst().getQuestManager().attemptQuestAwaiting(status.getAvailable().get(0), StartCause.ENTITY_INTERACT, player, null);
				}
			}
			// done
			return;
		}
	}

	private long lastInteractEvent = 0L;
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(PlayerInteractEvent event) {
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
		if (QuestCreator.inst().getQuestManager().check(event)) {
			return;
		}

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
				if (player.isSneaking() && activator.getSneakClickCancel(player)) {
					new ConfirmGUI("confirm_gui_quest_cancel") {
						@Override
						protected void onConfirm() {
							PlayerStatus status = activator.getStatus(player, StartCause.BLOCK_INTERACT);
							for (Quest quest : status.getProgress()) {
								// can't stop
								Player leader = quest.getLeader().getPlayer();
								if (!quest.getModel().getAllowStop(leader) && !QCPerm.QUESTCREATOR_ADMIN.has(player)) {
									QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(player, "{quest}", quest.getModel().getName(leader));
									return;
								}
								// stop
								quest.stop(StopCause.BLOCK_CANCEL, false, false, true);
							}
						}
					}.open(player);
				}
				// not cancelling
				else {
					// open GUI
					PlayerStatus status = activator.getStatus(player, StartCause.BLOCK_INTERACT);
					if (status.getAll().size() >= activator.getMinQuestsForGui(player)) {
						ClickType clickTypeInfo = activator.getGuiClickTypeInfo(player);
						ClickType clickTypeStart = activator.getGuiClickTypeStart(player);
						ClickType clickTypeStop = activator.getGuiClickTypeStop(player);
						boolean showQuestAvailable = activator.getGuiShowQuestAvailable(player);
						boolean showQuestProgress = activator.getGuiShowQuestProgress(player);
						boolean showQuestCooldown = activator.getGuiShowQuestCooldown(player);
						boolean showQuestCompleted = activator.getGuiShowQuestCompleted(player);
						boolean showQuestUnavailable = activator.getGuiShowQuestUnavailable(player);
						QGui.buildStatus(player, status, StartCause.BLOCK_INTERACT, clickTypeInfo, clickTypeStart, clickTypeStop, showQuestAvailable,
								showQuestProgress, showQuestCooldown, showQuestCompleted, showQuestUnavailable).open(player);
					}
					// start first available
					else if (!status.getAvailable().isEmpty()) {
						QuestCreator.inst().getQuestManager().attemptQuestAwaiting(status.getAvailable().get(0), StartCause.BLOCK_INTERACT, player, null);
					}
				}
				// done
				return;
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(ProjectileHitEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(HorseJumpEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(ExpBottleEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PotionSplashEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerBedEnterEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerBedLeaveEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerBucketFillEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerExpChangeEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerFishEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerShearEntityEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(VehicleEnterEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(VehicleExitEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(QuestDivergeEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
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
		List<Quest> quests = QuestCreator.inst().getData().getQuests().getElements(new PCUser(player));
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
			if ((Mat.from(cursor).isAir() && currentLinked)) {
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

	// update quests
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void eventMonitor(InventoryClickEvent event) {
		QuestCreator.inst().getQuestManager().check(event);
	}

	private boolean isLinked(List<Quest> quests, ItemStack item) {
		if (!Mat.from(item).isAir()) {
			for (Quest quest : quests) {
				if (quest.isItemLinked(item)) {
					return true;
				}
			}
		}
		return false;
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(EntityDamageByEntityEvent event) {
		if (event.getDamager() instanceof Player) {
			Player player = (Player) event.getDamager();
			Entity mob = event.getEntity();
			for (Quest quest : QuestCreator.inst().getData().getQuests().getAll().values()) {
				if (quest.isMobLinked(mob)) {
					if (quest.isUser(new PCUser(player))) {
						return;
					} else {
						event.setCancelled(true);
						QCLocale.MSG_QUESTCREATOR_CANTDAMAGEMOB.send(player);
					}
				}
			}
			// TODO : PLAYER_MOB_DAMAGE object
		} else if (event.getEntity() instanceof Player) {
			Player player = (Player) event.getEntity();
			Entity mob = event.getDamager();
			for (Quest quest : QuestCreator.inst().getData().getQuests().getAll().values()) {
				if (quest.isMobLinked(mob)) {
					if (quest.isUser(new PCUser(player))) {
						return;
					} else {
						event.setCancelled(true);
					}
				}
			}
			// TODO : PLAYER_MOB_DAMAGED object
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void event(EntityTargetEvent event) {
		if (event.getTarget() instanceof Player) {
			Player player = (Player) event.getTarget();
			Entity mob = event.getEntity();
			for (Quest quest : QuestCreator.inst().getData().getQuests().getAll().values()) {
				if (quest.isMobLinked(mob)) {
					event.setCancelled(!quest.isUser(new PCUser(player)));
					return;
				}
			}
		}
	}

}
