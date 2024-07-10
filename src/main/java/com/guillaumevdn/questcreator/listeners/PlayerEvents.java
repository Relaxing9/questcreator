package com.guillaumevdn.questcreator.listeners;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockMultiPlaceEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import com.guillaumevdn.gcore.lib.chat.PlayerChatEvent;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.player.PhysicalClickType;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.BoardLocalPlayerBlocksQC;
import com.guillaumevdn.questcreator.data.BoardLocalQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.activator.ActivatorTypes;
import com.guillaumevdn.questcreator.lib.activator.element.ElementActivator;
import com.guillaumevdn.questcreator.lib.activator.type.ActivatorTypePositionsInteract;
import com.guillaumevdn.questcreator.lib.checkpoint.CheckpointRestoreType;
import com.guillaumevdn.questcreator.lib.event.blockstate.PlayerBlockStateIgniteEvent;
import com.guillaumevdn.questcreator.lib.journal.JournalUtils;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypes;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestUtils;

/**
 * @author GuillaumeVDN
 */
public class PlayerEvents implements Listener {

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void event(PlayerInteractAtEntityEvent event) {
		if (event.getRightClicked().getType().equals(EntityType.ARMOR_STAND)) { // armor stands apparently sometimes don't trigger this event
			if (Version.ATLEAST_1_9) {
				EventRegistry.inst().PLAYER_INTERACT_ENTITY.onEvent(new PlayerInteractEntityEvent(event.getPlayer(), event.getRightClicked(), event.getHand()));
			} else {
				EventRegistry.inst().PLAYER_INTERACT_ENTITY.onEvent(new PlayerInteractEntityEvent(event.getPlayer(), event.getRightClicked()));
			}
		}
	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void event(BlockMultiPlaceEvent event) {
		EventRegistry.inst().BLOCK_PLACE.onEvent(new BlockPlaceEvent(event.getBlock(), event.getBlockReplacedState(), event.getBlockAgainst(),
				event.getItemInHand(), event.getPlayer(), event.canBuild()));
	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void event(PlayerToggleFlightEvent event) {
		// camera mode
		if (!event.isFlying()) {
			UserQC.forCached(event.getPlayer(), user -> {
				if (user.cachedActiveQuestsStreamResult(str -> str.anyMatch(Quest::isCameraMode))) {
					event.setCancelled(true);
				}
			});
		}
	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void event(final PlayerDeathEvent event) {
		// quest items
		Player player = event.getEntity();
		if (!event.getKeepInventory()) {
			CollectionUtils.iterate(event.getDrops(), (next, it) -> {
				Quest quest = QuestUtils.getLinkedQuest(next);
				if (quest != null) {
					it.remove();
					BoardLocalQC.inst().addRespawnGive(player.getUniqueId(), next);
				}
			});
		}
	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void event(PlayerRespawnEvent event) {
		new BukkitRunnable() {

			@Override
			public void run() {
				// give respawn items
				Player player = event.getPlayer();
				List<ItemStack> list = BoardLocalQC.inst().getRespawnGive(player.getUniqueId());
				if (!list.isEmpty()) {
					list.forEach(item -> ItemUtils.give(player, item, false));
					player.updateInventory();
					BoardLocalQC.inst().clearRespawnGive(player.getUniqueId());
				}
				// restore checkpoints
				UserQC.fetch(player, user -> {
					user.getCachedActiveQuests().forEach(quest -> { // copy cached active quests ; risk of deadlock if there's an error (and fast-fail) while
																	// restoring checkpoint
						if (quest.getCheckpoint() != null) {
							CheckpointRestoreType restoreType = quest.getCheckpoint().getElement(quest).getRestoreOnRespawn().parse(quest).orNull();
							if (restoreType != null) {
								quest.getCheckpoint().restore(quest, restoreType);
							}
						}
					});
				});
			}

		}.runTaskLater(QuestCreator.inst(), 10L);
	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void event(final PlayerChatEvent event) {
		Player player = event.getPlayer();
		// disallowed command
		if (event.isCommand()) {
			UserQC.forCached(player, user -> {
				String command = event.getMessage();
				if (user.cachedActiveQuestsStreamResult(
						str -> str.anyMatch(quest -> !quest.getModel().getCommandRestriction().isAllowed(command, player, quest)))) {
					event.setCancelled(true);
				}
			});
		}
		// remove recipients that have quests from the chat message
		else {
			try {
				CollectionUtils.iterate(event.getRecipients(), (n, it) -> {
					Player next = ObjectUtils.castOrNull(n, Player.class);
					UserQC user = next == null ? null : UserQC.cachedOrNull(next);
					if (user != null && !PermissionQC.inst().questcreatorBypassHideChat.has(next)) {
						if (user.cachedActiveQuestsStreamResult(str -> str.anyMatch(quest -> quest.mustHideChat(user.getUniqueId())))) {
							it.remove();
						}
					}
				});
			} catch (UnsupportedOperationException ignored) {
			}
		}
	}

	private Map<Player, Long> lastInteractEvents = new HashMap<>();

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void event(PlayerInteractEvent event) {
		// sometimes the event is thrown twice ; add a cooldown to prevent double checking
		Player player = event.getPlayer();
		if (System.currentTimeMillis() - lastInteractEvents.computeIfAbsent(player, __ -> 0L) < 50L) {
			return;
		}
		lastInteractEvents.put(player, System.currentTimeMillis());

		// quest journal
		if (JournalUtils.isEnabled() && JournalUtils.isJournal(event.getItem())) {
			return;
		}

		// activator
		if (event.getClickedBlock() != null) {
			Replacer replacer = Replacer.justPlayer(player);
			for (ElementActivator activator : ConfigQC.activatorsByType.get(ActivatorTypes.inst().POSITIONS_INTERACT).values()) {
				if (!activator.getLoadErrors().isEmpty()) {
					continue;
				}
				ActivatorTypePositionsInteract type = (ActivatorTypePositionsInteract) activator.getType();
				if (type.match(activator, event.getClickedBlock().getLocation(), replacer)) {
					type.onClick(activator, event.getAction().toString().contains("RIGHT") ? PhysicalClickType.RIGHT_CLICK
							: PhysicalClickType.LEFT_CLICK /* consider physical actions as left click */, player);
					return;
				}
			}
		}
	}

	@EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
	public void event(InventoryClickEvent event) {
		if (JournalUtils.isEnabled() && JournalUtils.isJournal(event.getCurrentItem())) {
			event.setCancelled(true);
		}
	}

	/*
	 * // this is now done directly in onEvent callback, because of PLAYER_BLOCKS_STRIP (which is a block place event) and
	 * other things
	 * 
	 * @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void event(BlockPlaceEvent event) {
	 * BoardLocalQC.inst().setPlacedByPlayer(event.getBlock()); }
	 * 
	 * @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true) public void event(BlockBreakEvent event) {
	 * BoardLocalQC.inst().removePlacedByPlayer(event.getBlock()); }
	 */

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(BlockPistonExtendEvent event) {
		int i = 0;
		for (Block block : event.getBlocks()) {
			if (BoardLocalPlayerBlocksQC.inst().wasPlacedByPlayer(block)) {
				if (i == 0) {
					BoardLocalPlayerBlocksQC.inst().removePlacedByPlayer(block); // remove only first block ; other blocks will be shifted
				}
				BoardLocalPlayerBlocksQC.inst().setPlacedByPlayer(block.getRelative(event.getDirection()));
			}
			++i;
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(BlockPistonRetractEvent event) {
		for (Block block : event.getBlocks()) {
			if (BoardLocalPlayerBlocksQC.inst().wasPlacedByPlayer(block)) {
				BoardLocalPlayerBlocksQC.inst().removePlacedByPlayer(block);
				BoardLocalPlayerBlocksQC.inst().setPlacedByPlayer(block.getRelative(event.getDirection()));
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(BlockExplodeEvent event) {
		BoardLocalPlayerBlocksQC.inst().removePlacedByPlayer(event.getBlock());
		event.blockList().forEach(block -> BoardLocalPlayerBlocksQC.inst().removePlacedByPlayer(block));
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerBlockStateIgniteEvent event) {
		WorkerQC.inst().setIgnitedByPlayer(event.getOnFire());
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(BlockBurnEvent event) {
		WorkerQC.inst().removeIgnitedByPlayer(event.getBlock());
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerTeleportEvent event) {
		Player player = event.getPlayer();
		if (QuestObjectTypes.inst().PLAYER_ELYTRA_FLY_DISTANCE != null) {
			QuestObjectTypes.inst().PLAYER_ELYTRA_FLY_DISTANCE.lastLocations.forEach((prog, map) -> map.remove(player));
		}
		QuestObjectTypes.inst().PLAYER_MOVE_BY_FOOT_DISTANCE.lastLocations.forEach((prog, map) -> map.remove(player));
		QuestObjectTypes.inst().PLAYER_SPRINT_DISTANCE.lastLocations.forEach((prog, map) -> map.remove(player));
		QuestObjectTypes.inst().PLAYER_SWIM_DISTANCE.lastLocations.forEach((prog, map) -> map.remove(player));
		QuestObjectTypes.inst().PLAYER_VEHICLE_DISTANCE.lastLocations.forEach((prog, map) -> map.remove(player));
		QuestObjectTypes.inst().PLAYER_WALK_DISTANCE.lastLocations.forEach((prog, map) -> map.remove(player));
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerToggleSneakEvent event) {
		Player player = event.getPlayer();
		if (player.isSneaking()) {
			QuestObjectTypes.inst().SERVER_ACTIONS.waitingPromptSneak.iterate((prog, value, iter) -> {
				if (value.isPlayer(player)) {
					WorkerQC.inst().logSpam(null, null, player, () -> ">>>> confirmed prompt");
					iter.remove();
					iter.stop();
				}
			});
		}
	}

}
