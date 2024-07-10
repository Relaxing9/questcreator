package com.guillaumevdn.questcreator.listeners;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.BrewingStand;
import org.bukkit.block.Furnace;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.Villager;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.entity.ExpBottleEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerEggThrowEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.inventory.FurnaceInventory;
import org.bukkit.inventory.ItemStack;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.compatibility.material.CommonMats;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat;
import com.guillaumevdn.gcore.lib.compatibility.material.Mat.OptionalMat;
import com.guillaumevdn.gcore.lib.entity.EntityUtils;
import com.guillaumevdn.gcore.lib.gui.InventoryState;
import com.guillaumevdn.gcore.lib.gui.PlayerInventoryState;
import com.guillaumevdn.gcore.lib.item.ItemUtils;
import com.guillaumevdn.gcore.lib.location.Point;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.player.PhysicalClickType;
import com.guillaumevdn.gcore.lib.tuple.Pair;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.BoardLocalPlayerBlocksQC;
import com.guillaumevdn.questcreator.data.furnaces.BoardLocalPlayerFurnacesQC;
import com.guillaumevdn.questcreator.data.furnaces.FurnaceData;
import com.guillaumevdn.questcreator.lib.event.EntityDamagePlayerEvent;
import com.guillaumevdn.questcreator.lib.event.EntityDeathNearPlayerEvent;
import com.guillaumevdn.questcreator.lib.event.PlayerBrewPotionEvent;
import com.guillaumevdn.questcreator.lib.event.PlayerCraftedItemsEvent;
import com.guillaumevdn.questcreator.lib.event.PlayerDamageEntityEvent;
import com.guillaumevdn.questcreator.lib.event.PlayerInteractItemEvent;
import com.guillaumevdn.questcreator.lib.event.PlayerItemEnchantEvent;
import com.guillaumevdn.questcreator.lib.event.PlayerItemFishEvent;
import com.guillaumevdn.questcreator.lib.event.PlayerItemThrowEvent;
import com.guillaumevdn.questcreator.lib.event.PlayerKillEntityEvent;
import com.guillaumevdn.questcreator.lib.event.PlayerManipulatedContainerEvent;
import com.guillaumevdn.questcreator.lib.event.PlayerRepairItemEvent;
import com.guillaumevdn.questcreator.lib.event.PlayerSmeltItemsEvent;
import com.guillaumevdn.questcreator.lib.event.PlayerSpawnedEntityEvent;
import com.guillaumevdn.questcreator.lib.event.PlayerTradedVillagerEvent;
import com.guillaumevdn.questcreator.lib.event.TurtlesBreedEvent;
import com.guillaumevdn.questcreator.lib.event.blockstate.BlockStateBreakEvent;
import com.guillaumevdn.questcreator.lib.event.blockstate.BlockStateInteractEvent;
import com.guillaumevdn.questcreator.lib.event.blockstate.BlockStatePlaceEvent;
import com.guillaumevdn.questcreator.lib.event.blockstate.PlayerBlockStateIgniteEvent;
import com.guillaumevdn.questcreator.lib.object.EventRegistry;
import com.guillaumevdn.questcreator.lib.object.type.QuestObjectTypes;

/**
 * @author GuillaumeVDN
 */
public final class CustomEvents implements Listener {

	// ----- utils

	private final Object __VALUE = new Object();

	public static boolean hasQuestWith(HumanEntity player, Class<? extends Event> eventClazz) {
		return WorkerQC.inst().hasQuestsToProcess(eventClazz, player.getUniqueId());
	}

	// ----- custom events for quests objects progression (simple "wrappers")

	@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
	public void eventCustom(BlockBreakEvent event) {
		BlockStateBreakEvent ev = new BlockStateBreakEvent(CollectionUtils.asList(event.getBlock().getState()), event.getPlayer());
		ev.setCancelled(event.isCancelled());
		EventRegistry.inst().BLOCK_BREAK.onEvent(ev, () -> {
			BoardLocalPlayerBlocksQC.inst().removePlacedByPlayer(event.getBlock());
		});
		event.setCancelled(ev.isCancelled());
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
	public void eventCustom(BlockPlaceEvent event) {
		EventRegistry.inst().BLOCK_PLACE.onEvent(new BlockStatePlaceEvent(event), () -> {
			BoardLocalPlayerBlocksQC.inst().setPlacedByPlayer(event.getBlock());
		});
	}

	@EventHandler(ignoreCancelled = false, priority = EventPriority.HIGHEST)
	public void eventCustom(PlayerInteractEvent event) {
		if (event.isCancelled() && !event.getAction().toString().contains("AIR")) { // only ignore isCancelled when RIGHT_CLICK_AIR or LEFT_CLICK_AIR
			return;
		}

		EventRegistry.inst().BLOCK_INTERACT.onEvent(new BlockStateInteractEvent(event));
		if (Mat.fromBlock(event.getClickedBlock()).orAir().getData().getDataName().equals("PUMPKIN")
				&& Mat.fromItem(event.getItem()).orAir().getData().getDataName().equals("SHEARS")) {
			final BlockState replacedState = event.getClickedBlock().getState();
			QuestCreator.inst().operateAsync(() -> {
				EventRegistry.inst().BLOCK_INTERACT
						.onEvent(new BlockStatePlaceEvent(event, event.getPlayer(), replacedState, event.getClickedBlock().getState(), event.getItem()));
			});
		}
	}

	// ----- items repairing / enchanting with an anvil (= craft object)

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR) // usage of an anvil or grindstone
	public void eventAnvil(InventoryClickEvent event) {

		Player player = (Player) event.getWhoClicked();
		final boolean grindstone = event.getView().getTopInventory().getType().name().equals("GRINDSTONE");
		final boolean hasRepair = hasQuestWith(player, PlayerRepairItemEvent.class);
		final boolean hasCraft = !grindstone && hasQuestWith(player, PlayerCraftedItemsEvent.class);
		if (!hasRepair && !hasCraft)
			return;

		// invalid event type
		if (event instanceof CraftItemEvent)
			return;
		if (event.getView().getTopInventory() == null)
			return;

		if (!event.getView().getTopInventory().getType().equals(InventoryType.ANVIL) && !grindstone)
			return;
		if (event.getRawSlot() != 2)
			return;

		// no result
		ItemStack result = event.getCurrentItem();
		OptionalMat matResult = Mat.fromItem(result);
		if (result == null)
			return;

		ItemStack cost1 = event.getView().getTopInventory().getContents()[0];
		ItemStack cost2 = event.getView().getTopInventory().getContents()[1];
		OptionalMat matCost1 = Mat.fromItem(cost1);
		OptionalMat matCost2 = Mat.fromItem(cost2);

		// not a reparation or enchantment (cost1 and result must be of same type)
		if (!matCost1.equals(matResult))
			return;
		if (!matCost2.isPresent())
			return;

		// repairing : items must be damageable and have the same type (except durability)
		if (hasRepair && matCost1.get().getData().isDamageable()
				&& matCost1.equals(matResult) /*
												 * do not check cost2, because it might be a diamond for instance ; do not check actual item match, because of
												 * anvil NBT count
												 */) {
			final ItemStack rep = result.clone(); // otherwise, on shift clicks, the type of initial repaired changes to AIR
			ConfigGCore.customEventsThread.operateLater(QuestCreator.inst(), () -> {
				if (!event.isCancelled()) {
					Bukkit.getPluginManager().callEvent(new PlayerRepairItemEvent(event, cost1, cost2, rep));
				}
			}, null, 1);
		}

		// result has different enchantments
		if (hasCraft && !ItemUtils.haveSameEnchants(cost1, result)) {
			// progress quests with fake crafting event
			final ItemStack rep = result.clone(); // clone, otherwise, on shift clicks, the type of initial repaired changes to AIR
			ConfigGCore.customEventsThread.operateLater(QuestCreator.inst(), () -> {
				if (!event.isCancelled()) {
					Map<Integer, ItemStack> removed = CollectionUtils.asMap(0, cost1, 1, cost2);
					Map<Integer, ItemStack> added = CollectionUtils.asMap(2, rep);
					EventRegistry.inst().PLAYER_CRAFTED_ITEMS.onEvent(new PlayerCraftedItemsEvent(player, removed, added));
				}
			}, null, 1);
			return;
		}
	}

	// ----- wrapper for the vanilla enchant event

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void eventEnchant(EnchantItemEvent event) {
		Bukkit.getPluginManager().callEvent(new PlayerItemEnchantEvent(event));
	}

	// ----- items crafting

	private static final Integer DROPPED_SLOTS_DIFF = -500;
	public static final WeakHashMap<Player, List<ItemStack>> itemDrops = new WeakHashMap<>(1);

	public static void collectItemDropsFromCrafting(Player player, Map<Integer, ItemStack> result) {
		List<ItemStack> drops = itemDrops.get(player);
		if (drops != null) {
			int i = 0;
			for (ItemStack item : drops) {
				result.put(DROPPED_SLOTS_DIFF - ++i, item);
			}
			drops.clear(); // don't remove the list, clear it ; there might be multiple crafting tasks running
		}
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST) // lowest because of things like WildStacker
	public void eventDropCrafted(PlayerDropItemEvent event) {
		List<ItemStack> drops = itemDrops.get(event.getPlayer());
		if (drops != null) {
			drops.add(event.getItemDrop().getItemStack());
		}
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR) // usage of a crafting matrix (inventory or crafting table)
	public void eventCraft(CraftItemEvent event) {
		handleCraft(event, 1, false);
	}

	public static void handleCraft(InventoryClickEvent event, int delayTicks, boolean expectedCancellationState) {
		Player player = (Player) event.getWhoClicked();
		final boolean hasRepair = hasQuestWith(player, PlayerRepairItemEvent.class);
		final boolean hasCraft = hasQuestWith(player, PlayerCraftedItemsEvent.class);
		if (!hasRepair && !hasCraft)
			return;

		// build initial state
		PlayerInventoryState initialState = new PlayerInventoryState(player, event.getView().getTopInventory(), 1, 2, 3, 4, 5, 6, 7, 8, 9);
		itemDrops.computeIfAbsent(player, __ -> new ArrayList<>());

		// delay
		ConfigGCore.customEventsThread.operateLater(QuestCreator.inst(), () -> {
			if (event.isCancelled() == expectedCancellationState) {
				// get new state and given/received
				PlayerInventoryState newState = new PlayerInventoryState(player, event.getView().getTopInventory(), 1, 2, 3, 4, 5, 6, 7, 8, 9);
				Pair<Map<Integer, ItemStack>, Map<Integer, ItemStack>> changes = initialState.findChanges(newState);
				Map<Integer, ItemStack> removed = changes.getA();
				Map<Integer, ItemStack> added = changes.getB();
				collectItemDropsFromCrafting(player, added);

				// call craft event
				if (!(removed.isEmpty() && added.isEmpty())) {

					// should be a repair event ? (if any of the resulting item is damageable and has the same type
					if (removed.size() == 2 && added.size() == 1) { // always two costing items and one resulting
						Iterator<ItemStack> it = removed.values().iterator();
						ItemStack cost1 = it.next();
						ItemStack cost2 = it.next();
						ItemStack result = added.values().iterator().next();
						OptionalMat matCost1 = Mat.fromItem(cost1);

						if (matCost1.get().getData().isDamageable()
								&& matCost1.equals(Mat.fromItem(result)) /*
																			 * do not check cost2, because it might be a diamond for instance ; do not check
																			 * actual item match, because of anvil NBT count
																			 */) {
							if (hasRepair) {
								Bukkit.getPluginManager().callEvent(new PlayerRepairItemEvent(event, cost1, cost2, result));
							}
							return; // even if has no quest, return ; don't count repair as actual crafting for crafting quests
						}
					}

					// otherwise, regular craft event
					Bukkit.getPluginManager().callEvent(new PlayerCraftedItemsEvent(player, removed, added));
				}
			}
		}, null, delayTicks);
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR) // usage of a smithing table
	public void eventSmithingTable(InventoryClickEvent event) {
		if (!Version.ATLEAST_1_16)
			return;

		Player player = (Player) event.getWhoClicked();
		if (!hasQuestWith(player, PlayerCraftedItemsEvent.class))
			return;

		// ensure we're using the smithing table
		if (event instanceof CraftItemEvent)
			return;
		if (event.getView().getTopInventory() == null)
			return;
		if (!event.getView().getTopInventory().getType().equals(InventoryType.SMITHING))
			return;
		if (event.getRawSlot() != 2)
			return;

		// delay
		PlayerInventoryState initialState = new PlayerInventoryState(player, event.getView().getTopInventory(), 0, 1, 2);
		itemDrops.computeIfAbsent(player, __ -> new ArrayList<>());

		ConfigGCore.customEventsThread.operateLater(QuestCreator.inst(), () -> {
			if (!event.isCancelled()) {
				// get new state and given/received
				PlayerInventoryState newState = new PlayerInventoryState(player, event.getView().getTopInventory(), 0, 1, 2);
				Pair<Map<Integer, ItemStack>, Map<Integer, ItemStack>> changes = initialState.findChanges(newState);
				Map<Integer, ItemStack> removed = changes.getA();
				Map<Integer, ItemStack> added = changes.getB();
				collectItemDropsFromCrafting(player, added);

				// call craft event
				if (!(removed.isEmpty() && added.isEmpty())) {
					Bukkit.getPluginManager().callEvent(new PlayerCraftedItemsEvent(player, removed, added));
				}
			}
		}, null, 1);
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR) // usage of a stone cutter
	public void eventStoneCutter(InventoryClickEvent event) {
		if (!Version.ATLEAST_1_16)
			return;

		Player player = (Player) event.getWhoClicked();
		if (!hasQuestWith(player, PlayerCraftedItemsEvent.class))
			return;

		// ensure we're using the stonecutter
		if (event instanceof CraftItemEvent)
			return;
		if (event.getView().getTopInventory() == null)
			return;
		if (!event.getView().getTopInventory().getType().equals(InventoryType.STONECUTTER))
			return;
		if (event.getRawSlot() != 1)
			return;

		// delay
		PlayerInventoryState initialState = new PlayerInventoryState(player, event.getView().getTopInventory(), 0, 1);
		itemDrops.computeIfAbsent(player, __ -> new ArrayList<>());

		ConfigGCore.customEventsThread.operateLater(QuestCreator.inst(), () -> {
			if (!event.isCancelled()) {
				// get new state and given/received
				PlayerInventoryState newState = new PlayerInventoryState(player, event.getView().getTopInventory(), 0, 1);
				Pair<Map<Integer, ItemStack>, Map<Integer, ItemStack>> changes = initialState.findChanges(newState);
				Map<Integer, ItemStack> removed = changes.getA();
				Map<Integer, ItemStack> added = changes.getB();
				collectItemDropsFromCrafting(player, added);

				// call craft event
				if (!(removed.isEmpty() && added.isEmpty())) {
					Bukkit.getPluginManager().callEvent(new PlayerCraftedItemsEvent(player, removed, added));
				}
			}
		}, null, 1);
	}

	// ----- item interact

	@EventHandler(ignoreCancelled = false, priority = EventPriority.LOWEST)
	public void eventItemInteract(PlayerInteractEvent event) {
		if (!Mat.isVoid(event.getItem()) && hasQuestWith(event.getPlayer(), PlayerInteractItemEvent.class)) {
			PlayerInteractItemEvent evt = new PlayerInteractItemEvent(event, event.getItem(),
					PhysicalClickType.valueOf(event.getAction().toString().replace("_BLOCK", "").replace("_AIR", "")));
			Bukkit.getPluginManager().callEvent(evt);
			if (!event.isCancelled() && evt.isCancelled()) {
				event.setCancelled(true);
			}
		}
	}

	// ----- item fish

	private WeakHashMap<Player, Object> bitten = new WeakHashMap<>();
	// we use this to make sure the player was in BITE state (because he could just grab a random item on the ground, not in
	// water, see #111)
	// however in 1.8 there's no BITE state so don't check it

	@EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
	public void event(PlayerFishEvent event) {
		Player player = event.getPlayer();
		if (!hasQuestWith(player, PlayerItemFishEvent.class))
			return;

		// caught fish
		if (event.getState().equals(PlayerFishEvent.State.CAUGHT_FISH)) {
			// was biting
			if (!Version.ATLEAST_1_8 || bitten.containsKey(player)) {
				Item item = ObjectUtils.castOrNull(event.getCaught(), Item.class);
				// it's an item
				if (item != null) {
					PlayerItemFishEvent ev = new PlayerItemFishEvent(event, (Item) event.getCaught());
					Bukkit.getPluginManager().callEvent(ev);
					event.setCancelled(ev.isCancelled());
				}
			}
		}

		// update bite state regardless of the result
		if (Version.ATLEAST_1_8) {
			if (event.getState().equals(PlayerFishEvent.State.BITE)) {
				bitten.put(player, __VALUE);
			} else {
				bitten.remove(player);
			}
		}
	}

	// ----- block break such as sugar canes etc

	private final List<String> WITH_PHYSICS_UP = CollectionUtils.asList("SUGAR_CANE", "CACTUS", "BAMBOO", "TWISTING_VINES", "TWISTING_VINES_PLANT", "SEAGRASS",
			"KELP", "KELP_PLANT", "SEAGRASS", "TALL_SEAGRASS");
	private final List<String> WITH_PHYSICS_DOWN = CollectionUtils.asList("WEEPING_VINES", "WEEPING_VINES_PLANT", "VINES", "CAVE_VINES", "CAVE_VINES_PLANT");

	@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
	public void onEvent(BlockBreakEvent event) {
		Block block = event.getBlock();
		Player player = event.getPlayer();

		if (!hasQuestWith(player, BlockStateBreakEvent.class)) {
			return;
		}

		boolean up = WITH_PHYSICS_UP.contains(block.getType().name());
		boolean down = !up && WITH_PHYSICS_DOWN.contains(block.getType().name()) && hasQuestWith(player, BlockStateBreakEvent.class);

		if (up || down) {
			List<BlockState> blocks = new ArrayList<>();
			if (up) {
				while ((block = block.getRelative(BlockFace.UP)) != null && WITH_PHYSICS_UP.contains(block.getType().name())) {
					blocks.add(block.getState());
				}
			} else {
				while ((block = block.getRelative(BlockFace.DOWN)) != null && WITH_PHYSICS_DOWN.contains(block.getType().name())) {
					blocks.add(block.getState());
				}
			}
			ConfigGCore.customEventsThread.operateLater(QuestCreator.inst(), () -> {
				if (!event.isCancelled()) { // physics will have been applied
					EventRegistry.inst().BLOCK_BREAK.onEvent(new BlockStateBreakEvent(blocks, player));
				}
			}, null, 1);
		}
	}

	// ----- block fire

	private WeakHashMap<Player, Block> ignitedBlocks = new WeakHashMap<>();
	private WeakHashMap<Player, Object> ignitedBlocksNotSide = new WeakHashMap<>();
	private final List<String> CAN_IGNITE_FROM_SIDES = CollectionUtils.asList("WOOD", "LOG", "STAIRS", "SLAB"); // FIXME : temporary solution ; make it
																												// per-material with --IGNITABLE and
																												// --IGNITABLE_FROM_SIDES data in materials.yml

	@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
	public void eventIgnite(PlayerInteractEvent event) {
		if (event.getAction().equals(Action.RIGHT_CLICK_BLOCK) && !Mat.isVoid(event.getItem()) && event.getItem().getType().toString().equals("FLINT_AND_STEEL")
				&& hasQuestWith(event.getPlayer(), PlayerBlockStateIgniteEvent.class)) {
			if (event.getBlockFace().equals(BlockFace.UP)) {
				ignitedBlocks.put(event.getPlayer(), event.getClickedBlock());
			} else {
				String type = event.getClickedBlock().getType().toString();
				if (CAN_IGNITE_FROM_SIDES.stream().anyMatch(str -> type.contains(str))) {
					if (Mat.fromBlock(event.getClickedBlock().getRelative(event.getBlockFace()).getRelative(BlockFace.DOWN)).orAir().isAir()) {
						ignitedBlocks.put(event.getPlayer(), event.getClickedBlock());
					} else {
						ignitedBlocksNotSide.put(event.getPlayer(), __VALUE); // tried to ignite block from side but fire will go on the block below
					}
				} else {
					ignitedBlocksNotSide.put(event.getPlayer(), __VALUE);
				}
			}
		}
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
	public void eventIgnite(BlockIgniteEvent event) {
		Block onFire = ignitedBlocks.remove(event.getIgnitingEntity());
		if (onFire != null || ignitedBlocksNotSide.remove(event.getIgnitingEntity()) != null) {
			PlayerBlockStateIgniteEvent ev = new PlayerBlockStateIgniteEvent(event, onFire != null ? onFire : event.getBlock().getRelative(BlockFace.DOWN));
			Bukkit.getPluginManager().callEvent(ev);
			event.setCancelled(ev.isCancelled());
		}
	}

	// ----- entity damage

	@EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
	public void event(EntityDamageByEntityEvent event) {
		if (event.getDamager().getType().equals(EntityUtils.ENTITY_TYPE_FIREWORK_ROCKET)
				&& !QuestObjectTypes.inst().SERVER_FIREWORKS_LAUNCH.damageFireworks.contains(event.getDamager())) {
			event.setCancelled(true);
			event.setDamage(0d);
		}
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void eventHigh(EntityDamageByEntityEvent event) {
		Player damagerPlayer = ObjectUtils.castOrNull(event.getDamager(), Player.class);
		Player damagedPlayer = ObjectUtils.castOrNull(event.getEntity(), Player.class);
		if (damagerPlayer != null && hasQuestWith(damagerPlayer, PlayerDamageEntityEvent.class)) {
			Bukkit.getPluginManager().callEvent(new PlayerDamageEntityEvent(event, damagerPlayer, event.getEntity())); // cancellable is backed up by original
																														// event
		}
		if (damagedPlayer != null && hasQuestWith(damagedPlayer, EntityDamagePlayerEvent.class)) {
			Bukkit.getPluginManager().callEvent(new EntityDamagePlayerEvent(event, event.getDamager(), damagedPlayer)); // cancellable is backed up by original
																														// event
		}
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
	public void event(EntityDeathEvent event) {
		// mob kill event for players who have that object
		Player killer = event.getEntity().getKiller();
		if (killer == null && event.getEntity().getFireTicks() > 0) {
			EntityDamageByEntityEvent last = ObjectUtils.castOrNull(event.getEntity().getLastDamageCause(), EntityDamageByEntityEvent.class);
			if (last != null) {
				killer = ObjectUtils.castOrNull(last.getDamager(), Player.class);
			}
		}
		if (killer != null && !killer.equals(event.getEntity()) && hasQuestWith(killer, PlayerKillEntityEvent.class)) {
			Bukkit.getPluginManager().callEvent(new PlayerKillEntityEvent(event, killer, event.getEntity()));
		}

		// generate "death near" events for players who have that object
		Location loc = event.getEntity().getLocation();
		for (Player pl : loc.getWorld().getPlayers()) {
			if (WorkerQC.inst().hasQuestsToProcess(EntityDeathNearPlayerEvent.class, pl.getUniqueId())) {
				double distance = pl.getLocation().distance(loc);
				if (distance < 75d) {
					Bukkit.getPluginManager().callEvent(new EntityDeathNearPlayerEvent(event, pl, distance)); // trigger death near player object
				}
			}
		}
	}

	// ----- entity turtle breed

	private WeakHashMap<Player, Animals> lastClickedTurtle = new WeakHashMap<>();

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void event(PlayerInteractEntityEvent event) {
		Entity entity = event.getRightClicked();
		Player player = event.getPlayer();
		if (entity.getType().name().equals("TURTLE") && !((Animals) entity).isLoveMode()
				&& Mat.fromItem(player.getItemInHand()).orAir().getData().getDataName().equals("SEAGRASS")) {
			if (!hasQuestWith(player, TurtlesBreedEvent.class)) {
				return;
			}
			QuestCreator.inst().operateSyncLater(() -> {
				if (event.isCancelled()) {
					return;
				}
				Animals last = lastClickedTurtle.get(player);
				Animals current = (Animals) entity;
				if (last != null && !last.equals(current) && last.isLoveMode() && current.isLoveMode()) {
					lastClickedTurtle.remove(player);
					Bukkit.getPluginManager().callEvent(new TurtlesBreedEvent(last, entity, player));
					return;
				}
				lastClickedTurtle.put(player, current);
			}, 1);
		}
	}

	// ----- creature spawn

	private Map<EntityType, Player> entitySpawnType = new HashMap<>();

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(PlayerInteractEvent event) {
		if (event.getClickedBlock() != null && event.getAction().equals(Action.RIGHT_CLICK_BLOCK) && event.getItem() != null
				&& hasQuestWith(event.getPlayer(), PlayerSpawnedEntityEvent.class)) {
			EntityType spawnedType = null;
			Mat mat = Mat.fromItem(event.getItem()).orElse(null);
			if (mat != null) {
				if (mat.getData().getDataName().endsWith("_SPAWN_EGG")) {
					spawnedType = ObjectUtils.safeValueOf(mat.getData().getDataName().substring(0, "_SPAWN_EGG".length() - 3), EntityType.class);
				} else if (mat.getData().getDataName().equals("END_CRYSTAL")) {
					spawnedType = EntityUtils.ENTITY_TYPE_END_CRYSTAL;
				} else if (mat.getData().getDataName().equals("PAINTING")) {
					spawnedType = EntityType.PAINTING;
				}
			}
			if (spawnedType == null) {
				try {
					spawnedType = ((org.bukkit.inventory.meta.SpawnEggMeta) event.getItem().getItemMeta()).getSpawnedType();
				} catch (Throwable ignored) {
				}
			}
			if (spawnedType != null) {
				entitySpawnType.put(spawnedType, event.getPlayer());
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(CreatureSpawnEvent event) {
		if (event.getSpawnReason().toString().contains("EGG")) {
			Player player = entitySpawnType.remove(event.getEntity().getType());
			if (player != null) {
				Bukkit.getPluginManager().callEvent(new PlayerSpawnedEntityEvent(player, event.getEntity()));
			}
		}
	}

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void event(EntitySpawnEvent event) {
		Player player = entitySpawnType.remove(event.getEntity().getType());
		if (player != null) {
			Bukkit.getPluginManager().callEvent(new PlayerSpawnedEntityEvent(player, event.getEntity()));
		}
	}

	// ----- container manipulation

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void eventContainerManipulation(InventoryClickEvent clickEvent) {
		if (!hasQuestWith(clickEvent.getWhoClicked(), PlayerManipulatedContainerEvent.class)) {
			return;
		}

		// build initial state
		if (clickEvent.getClickedInventory() == null || clickEvent.getView().getTopInventory() == null) {
			return;
		}
		InventoryState initialState = new InventoryState(clickEvent.getView().getTopInventory(), 0,
				clickEvent.getView().getTopInventory().getContents().length - 1);

		// delay
		ConfigGCore.customEventsThread.operateLater(QuestCreator.inst(), () -> {
			if (!clickEvent.isCancelled()) {
				// get new state and given/received
				InventoryState newState = new InventoryState(clickEvent.getView().getTopInventory(), 0,
						clickEvent.getView().getTopInventory().getContents().length - 1);
				Pair<Map<Integer, ItemStack>, Map<Integer, ItemStack>> changes = initialState.findChanges(newState);
				Map<Integer, ItemStack> removed = changes.getA();
				Map<Integer, ItemStack> added = changes.getB();

				// call craft event
				if (!(removed.isEmpty() && added.isEmpty())) {
					Bukkit.getPluginManager().callEvent(new PlayerManipulatedContainerEvent(clickEvent, initialState, newState, removed, added));
				}
			}
		}, null, 1);
	}

	// ----- trading with villagers

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void eventVillagers(InventoryClickEvent event) {
		Player player = (Player) event.getWhoClicked();
		if (!hasQuestWith(player, PlayerTradedVillagerEvent.class))
			return;

		// ensure we're trading
		if (event instanceof CraftItemEvent)
			return;
		if (event.getView().getTopInventory() == null)
			return;
		if (!event.getView().getTopInventory().getType().equals(InventoryType.MERCHANT))
			return;
		if (event.getRawSlot() != 2)
			return;
		Villager villager = ObjectUtils.castOrNull(event.getView().getTopInventory().getHolder(), Villager.class);
		if (villager == null)
			return;

		// build initial state
		PlayerInventoryState initialState = new PlayerInventoryState(player, villager.getInventory(), 0, 1);

		// delay
		ConfigGCore.customEventsThread.operateLater(QuestCreator.inst(), () -> {
			if (!event.isCancelled()) {
				// get new state and given/received
				PlayerInventoryState newState = new PlayerInventoryState(player, villager.getInventory(), 0, 1);
				Pair<Map<Integer, ItemStack>, Map<Integer, ItemStack>> changes = initialState.findChanges(newState);
				Map<Integer, ItemStack> removed = changes.getA();
				Map<Integer, ItemStack> added = changes.getB();
				// call trade event
				if (!(removed.isEmpty() && added.isEmpty())) {
					Bukkit.getPluginManager().callEvent(new PlayerTradedVillagerEvent(villager, event, removed, added));
				}
			}
		}, null, 1);
	}

	// ----- potion throw

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void event(PotionSplashEvent og) {
		Player player = ObjectUtils.castOrNull(og.getPotion().getShooter(), Player.class);
		if (player != null && hasQuestWith(player, PlayerItemThrowEvent.class)) {
			PlayerItemThrowEvent event = new PlayerItemThrowEvent(player, og.getPotion().getItem(), og.getPotion().getLocation());
			Bukkit.getPluginManager().callEvent(event);
			if (event.isCancelled()) {
				og.setCancelled(true);
			}
		}
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void event(ExpBottleEvent og) {
		Player player = ObjectUtils.castOrNull(og.getEntity().getShooter(), Player.class);
		if (player != null && hasQuestWith(player, PlayerItemThrowEvent.class)) {
			PlayerItemThrowEvent event = new PlayerItemThrowEvent(player,
					Version.ATLEAST_1_13 ? og.getEntity().getItem() : Mat.firstFromIdOrDataName("EXPERIENCE_BOTTLE").get().newStack(),
					og.getEntity().getLocation());
			Bukkit.getPluginManager().callEvent(event);
			if (event.isCancelled()) {
				og.setExperience(0);
				og.setShowEffect(false);
			}
		}
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void event(PlayerEggThrowEvent og) {
		Player player = ObjectUtils.castOrNull(og.getEgg().getShooter(), Player.class);
		if (player != null && hasQuestWith(player, PlayerItemThrowEvent.class)) {
			PlayerItemThrowEvent event = new PlayerItemThrowEvent(player,
					Version.ATLEAST_1_13 ? og.getEgg().getItem() : Mat.firstFromIdOrDataName("EGG").get().newStack(), og.getEgg().getLocation());
			Bukkit.getPluginManager().callEvent(event);
			if (event.isCancelled()) {
				og.setHatching(false);
			}
		}
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void event(ProjectileHitEvent og) {
		Snowball snowball = ObjectUtils.castOrNull(og.getEntity(), Snowball.class);
		Player player = snowball == null ? null : ObjectUtils.castOrNull(snowball.getShooter(), Player.class);
		if (player != null && hasQuestWith(player, PlayerItemThrowEvent.class)) {
			Bukkit.getPluginManager().callEvent(new PlayerItemThrowEvent(player,
					Version.ATLEAST_1_13 ? snowball.getItem() : Mat.firstFromIdOrDataName("SNOWBALL").get().newStack(), snowball.getLocation()));
		}
	}

	// ----- potion brewing

	private static class BrewingStandData {

		private UUID player;
		private InventoryState currentState;

		private BrewingStandData(UUID player, InventoryState currentState) {
			this.player = player;
			this.currentState = currentState;
		}

	}

	private Map<Block, BrewingStandData> brewingStandInventories = new HashMap<>();

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void eventPotionBrewing(InventoryClickEvent event) {
		if (event.getView().getTopInventory() != null && event.getView().getTopInventory().getType().equals(InventoryType.BREWING)) {
			Player player = (Player) event.getWhoClicked();
			if (!hasQuestWith(player, PlayerBrewPotionEvent.class))
				return;

			// build initial state
			BrewerInventory inv = (BrewerInventory) event.getView().getTopInventory();
			QuestCreator.inst().operateSyncLater(() -> { // we're accessing the tile, so is has to be synchronous
				if (!event.isCancelled()) {
					InventoryState newState = new InventoryState(inv, 0, 4);
					brewingStandInventories.put(inv.getHolder().getBlock(), new BrewingStandData(player.getUniqueId(), newState));
				}
			}, null, 1);
		}
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void event(BrewEvent event) {
		BrewingStand stand = event.getBlock().getState() != null && event.getBlock().getState() instanceof BrewingStand
				? (BrewingStand) event.getBlock().getState()
				: null;
		BrewingStandData data = stand == null ? null : brewingStandInventories.remove(stand.getBlock());
		if (data != null) {
			// delay
			ConfigGCore.customEventsThread.operateLater(QuestCreator.inst(), () -> {
				if (!event.isCancelled()) {
					// get new state and given/received
					InventoryState newState = new InventoryState(event.getContents(), 0, 4);
					Pair<Map<Integer, ItemStack>, Map<Integer, ItemStack>> changes = data.currentState.findChanges(newState);
					Map<Integer, ItemStack> added = changes.getB();
					// call brew event
					if (!added.isEmpty()) {
						for (int slot : added.keySet()) {
							Bukkit.getPluginManager().callEvent(new PlayerBrewPotionEvent(event, data.player, stand, slot, added.get(slot)));
						}
					}
					// update state
					brewingStandInventories.put(stand.getBlock(), new BrewingStandData(data.player, newState));
				}
			}, null, 1);
		}
	}

	// ----- furnace burning

	private static final List<String> FURNACE_INVENTORIES_CONTAINS = CollectionUtils.asList("FURNACE", "SMOKER");

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void eventFurnaceBurning(InventoryClickEvent event) {
		if (event.getView().getTopInventory() != null
				&& FURNACE_INVENTORIES_CONTAINS.stream().anyMatch(type -> event.getView().getTopInventory().getType().toString().contains(type))) {
			Player player = (Player) event.getWhoClicked();
			if (!hasQuestWith(player, PlayerSmeltItemsEvent.class))
				return;

			// build initial state
			FurnaceInventory inv = (FurnaceInventory) event.getView().getTopInventory();
			Block block = inv.getHolder().getBlock(); // keep this here otherwise an async error might be thrown
			ConfigGCore.customEventsThread.operateLater(QuestCreator.inst(), () -> {
				if (!event.isCancelled()) {
					InventoryState newState = new InventoryState(inv, 0, 2);
					BoardLocalPlayerFurnacesQC.inst().putValue(new Point(block), new FurnaceData(player.getUniqueId(), newState));
				}
			}, null, 1);
		}
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void event(FurnaceSmeltEvent event) {
		Furnace furnace = ObjectUtils.castOrNull(event.getBlock().getState(), Furnace.class);
		if (furnace != null && !Mat.fromBlock(event.getBlock().getRelative(BlockFace.DOWN)).orAir().equals(CommonMats.HOPPER)) { // hoppers are processed
																																	// independantly
			Point point = new Point(event.getBlock());
			FurnaceData data = BoardLocalPlayerFurnacesQC.inst().getCachedValue(point);
			if (data != null) {

				QuestCreator.inst().operateSyncLater(() -> {
					if (!event.isCancelled()) {
						InventoryState newState = new InventoryState(furnace.getInventory(), 0, 2);
						Pair<Map<Integer, ItemStack>, Map<Integer, ItemStack>> changes = data.getCurrentState().findChanges(newState);
						Map<Integer, ItemStack> removed = changes.getA();
						Map<Integer, ItemStack> added = changes.getB();

						// call smelt event
						if (!(removed.isEmpty() && added.isEmpty())) {
							EventRegistry.inst().PLAYER_MELT_ITEMS
									.onEvent(new PlayerSmeltItemsEvent(data.getPlayer(), furnace, data.getCurrentState(), newState, removed, added), () -> {
										// update state ; we might have modified the inventory state (with the 'take' setting for instance), so we need to
										// refetch latest
										BoardLocalPlayerFurnacesQC.inst().putValue(point,
												new FurnaceData(data.getPlayer(), new InventoryState(furnace.getInventory(), 0, 2)));
									});
						}
					}
				}, 1);
			}
		}
	}

	@EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
	public void event(InventoryMoveItemEvent event) {
		if (event.getDestination().getType().equals(InventoryType.HOPPER)
				&& FURNACE_INVENTORIES_CONTAINS.stream().anyMatch(type -> event.getSource().getType().toString().contains(type))) {
			BoardLocalPlayerFurnacesQC.inst()
					.streamResult(str -> str.filter(f -> event.getSource().equals(f.getValue().getCurrentState().getInventory())).findFirst()).ifPresent(f -> {
						Point point = f.getKey();
						FurnaceData data = f.getValue();
						Furnace furnace = ObjectUtils.castOrNull(point.toBlock().getState(), Furnace.class);
						if (furnace != null) {
							ItemStack item = event.getItem().clone(); // lunaire de devoir clone l'item (sinon c'est AIR après la task)

							QuestCreator.inst().operateSyncLater(() -> {
								if (!event.isCancelled()) {
									InventoryState newState = new InventoryState(furnace.getInventory(), 0, 2);
									Pair<Map<Integer, ItemStack>, Map<Integer, ItemStack>> changes = data.getCurrentState().findChanges(newState);
									Map<Integer, ItemStack> removed = changes.getA();
									Map<Integer, ItemStack> added = changes.getB();
									added.put(2, item);

									// call smelt event
									if (!(removed.isEmpty() && added.isEmpty())) {
										EventRegistry.inst().PLAYER_MELT_ITEMS.onEvent(
												new PlayerSmeltItemsEvent(data.getPlayer(), furnace, data.getCurrentState(), newState, removed, added), () -> {
													// update state ; we might have modified the inventory state (with the 'take' setting for instance), so we
													// need to refetch latest
													BoardLocalPlayerFurnacesQC.inst().putValue(point,
															new FurnaceData(data.getPlayer(), new InventoryState(furnace.getInventory(), 0, 2)));
												});
									}
								}
							}, 1);
						}
					});
		}
	}

}
