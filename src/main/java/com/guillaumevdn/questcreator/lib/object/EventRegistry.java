package com.guillaumevdn.questcreator.lib.object;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPortalEnterEvent;
import org.bukkit.event.entity.EntityPortalExitEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.EntityTameEvent;
import org.bukkit.event.entity.HorseJumpEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerBedLeaveEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.event.world.StructureGrowEvent;
import org.spigotmc.event.entity.EntityDismountEvent;
import org.spigotmc.event.entity.EntityMountEvent;

import com.guillaumevdn.gcore.lib.chat.PlayerChatEvent;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.object.ObjectUtils;
import com.guillaumevdn.gcore.lib.plugin.PluginUtils;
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
import com.guillaumevdn.questcreator.lib.event.blockstate.EntityBlockStateFormEvent;
import com.guillaumevdn.questcreator.lib.event.blockstate.PlayerBlockStateIgniteEvent;
import com.guillaumevdn.questcreator.lib.object.type.player.item.PlayerInventoryChangedQuestEvent;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.chat.PlayerDivergeQuestChatEvent;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.gui.PlayerDivergeQuestGUIEvent;

/**
 * @author GuillaumeVDN
 */
public final class EventRegistry implements Listener {

	private static EventRegistry instance;

	public static EventRegistry inst() {
		return instance;
	}

	public EventRegistry() {
		instance = this;
		// register special events
		Class eventClass = ObjectUtils.safeClass("org.bukkit.event.player.PlayerAchievementAwardedEvent"); // <1.12 I believe ?
		if (eventClass != null) {
			PLAYER_ACHIEVEMENT_AWARDED = register(eventClass, "getPlayer");
		}
	}

	// ----- registration
	private Map<Class, QuestObjectEvent> events = new HashMap<>();

	public <E extends Event> QuestObjectEvent<E> register(Class<E> eventClass, String... getPlayerMethods) {
		return register(eventClass, EventPriority.HIGHEST, getPlayerMethods);
	}

	public <E extends Event> QuestObjectEvent<E> register(Class<E> eventClass, EventPriority priority, String... getPlayerMethods) {
		if (events.containsKey(eventClass)) {
			throw new IllegalStateException("Event " + eventClass.getName() + " is already registered");
		}
		QuestObjectEvent<E> object = new QuestObjectEvent<>(eventClass, priority, CollectionUtils.asList(getPlayerMethods), null);
		events.put(eventClass, object);
		object.registerListener();
		return object;
	}

	public void registerListeners() {
		events.values().forEach(QuestObjectEvent::registerListener);
	}

	public void unregisterListeners() {
		events.values().forEach(QuestObjectEvent::unregisterListener);
	}

	// ----- values
	public final QuestObjectEvent<BlockStateBreakEvent> BLOCK_BREAK = register(BlockStateBreakEvent.class, "getPlayer");
	public final QuestObjectEvent BLOCK_IGNITE = register(PlayerBlockStateIgniteEvent.class, "getPlayer");
	public final QuestObjectEvent BLOCK_PLACE = register(BlockStatePlaceEvent.class, "getPlayer");
	public final QuestObjectEvent BLOCK_INTERACT = register(BlockStateInteractEvent.class, "getPlayer");
	public final QuestObjectEvent ENTITY_BLOCK_FORM = !Version.ATLEAST_1_9 ? null : register(EntityBlockStateFormEvent.class, "getEntity");

	public final QuestObjectEvent STRUCTURE_GROW = register(StructureGrowEvent.class, "getPlayer");
	public final QuestObjectEvent PROJECTILE_HIT = register(ProjectileHitEvent.class, "getEntity", "getShooter");

	public final QuestObjectEvent ENTITY_BREED = !Version.ATLEAST_1_9 ? null
			: register(org.bukkit.event.entity.EntityBreedEvent.class,
					PluginUtils.getPlugin("WildStacker") != null ? EventPriority.LOWEST : EventPriority.HIGHEST, "getBreeder");
	public final QuestObjectEvent ENTITY_DISMOUNT = register(EntityDismountEvent.class, "getEntity");
	public final QuestObjectEvent ENTITY_DAMAGE = register(EntityDamageEvent.class, "getEntity");
	public final QuestObjectEvent PLAYER_DAMAGE_ENTITY_EVENT = register(PlayerDamageEntityEvent.class, "getDamager");
	public final QuestObjectEvent ENTITY_DAMAGE_PLAYER_EVENT = register(EntityDamagePlayerEvent.class, "getDamaged");
	public final QuestObjectEvent PLAYER_KILL_ENTITY_EVENT = register(PlayerKillEntityEvent.class, "getPlayer");
	public final QuestObjectEvent ENTITY_DEATH_NEARBY = register(EntityDeathNearPlayerEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_DEATH = register(PlayerDeathEvent.class,
			"getEntity"); /*
							 * { PLAYER_DEATH.setPreProcessor((event, __) -> { // delay progress because of a Citizens bug ; it's not a cancellable
							 * event so luckily don't even have to care about that QuestCreator.inst().operateSyncLater(() -> { if
							 * (!QuestCreator.inst().getIntegration("Citizens").isActivated() || System.currentTimeMillis() -
							 * IntegrationInstancePinataParty.lastNpcDeathEvent > 150L) { // progress for the killer AND the guy who died Player
							 * killer = event.getEntity().getKiller(); if (killer != null && !killer.equals(event.getEntity())) {
							 * WorkerQC.inst().copyQuestsToProcess(event, killer.getUniqueId()).forEach(quest -> {
							 * QuestUtilsProgress.progressAttemptQuest(quest, ENTITY_DEATH, event, killer); }); }
							 * ObjectUtils.ifCanBeCasted(event.getEntity(), Player.class, dead -> { WorkerQC.inst().copyQuestsToProcess(event,
							 * dead.getUniqueId()).forEach(quest -> { QuestUtilsProgress.progressAttemptQuest(quest, ENTITY_DEATH, event, dead); });
							 * }); } }, null, 2); return false; // don't progress quests automatically }); }
							 */
	public final QuestObjectEvent HORSE_JUMP = register(HorseJumpEvent.class, "getEntity", "getPassenger");
	public final QuestObjectEvent ENTITY_MOUNT = register(EntityMountEvent.class, "getEntity");
	public final QuestObjectEvent ENTITY_PORTAL_EXIT = register(EntityPortalExitEvent.class, "getEntity");
	public final QuestObjectEvent ENTITY_PORTAL_ENTER = register(EntityPortalEnterEvent.class, "getEntity");
	public final QuestObjectEvent ENTITY_REGAIN_HEALTH = register(EntityRegainHealthEvent.class, "getEntity");
	public final QuestObjectEvent ENTITY_TAME = register(EntityTameEvent.class, "getOwner");
	public final QuestObjectEvent TURTLES_BREED = register(TurtlesBreedEvent.class, "getBreeder");
	public final QuestObjectEvent ENTITY_TOGGLE_GLIDE = !Version.ATLEAST_1_9 ? null
			: register(org.bukkit.event.entity.EntityToggleGlideEvent.class, "getEntity");

	public QuestObjectEvent PLAYER_ACHIEVEMENT_AWARDED = null;
	public final QuestObjectEvent PLAYER_BED_LEAVE = register(PlayerBedLeaveEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_BED_ENTER = register(PlayerBedEnterEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_BREW_POTIONS = register(PlayerBrewPotionEvent.class, "getPlayerOnline"); // ignore offline, would be way too annoying
	public final QuestObjectEvent PLAYER_MELT_ITEMS = register(PlayerSmeltItemsEvent.class, "getPlayerOnline"); // ignore offline, would be way too annoying
	public final QuestObjectEvent PLAYER_BUCKET_FILL = register(PlayerBucketFillEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_CHAT = register(PlayerChatEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_CRAFTED_ITEMS = register(PlayerCraftedItemsEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_INVENTORY_CHANGED = register(PlayerInventoryChangedQuestEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_INTERACT_ITEM = register(PlayerInteractItemEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_DIVERGE_QUEST_CHAT = register(PlayerDivergeQuestChatEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_DIVERGE_QUEST_GUI = register(PlayerDivergeQuestGUIEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_DROP_ITEM = register(PlayerDropItemEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_EXP_CHANGE = register(PlayerExpChangeEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_FISH = register(PlayerItemFishEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_CATCH_ENTITY = register(PlayerFishEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_INTERACT_ENTITY = register(PlayerInteractEntityEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_ITEM_CONSUME = register(PlayerItemConsumeEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_ITEM_THROW = register(PlayerItemThrowEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_JOIN = register(PlayerJoinEvent.class, "getPlayer");
	{
		PLAYER_JOIN.setPreProcessor((event, player) -> false); // processed manually
	}
	public final QuestObjectEvent PLAYER_MANIPULATED_CONTAINER = register(PlayerManipulatedContainerEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_MOVE = register(PlayerMoveEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_PICKUP_ITEM = register(PlayerPickupItemEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_QUIT = register(PlayerQuitEvent.class, "getPlayer");
	{
		PLAYER_QUIT.setPreProcessor((event, player) -> false); // processed manually
	};
	public final QuestObjectEvent PLAYER_REPAIR_ITEM = register(PlayerRepairItemEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_RESPAWN = register(PlayerRespawnEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_SPAWNED_ENTITY = register(PlayerSpawnedEntityEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_SHEAR_ENTITY = register(PlayerShearEntityEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_TOGGLE_SNEAK = register(PlayerToggleSneakEvent.class, "getPlayer");
	public final QuestObjectEvent PLAYER_TRADE_VILLAGER = register(PlayerTradedVillagerEvent.class, "getPlayer");
	public final QuestObjectEvent VEHICLE_EXIT = register(VehicleExitEvent.class, "getExited");
	public final QuestObjectEvent VEHICLE_ENTER = register(VehicleEnterEvent.class, "getEntered");
	public final QuestObjectEvent ENCHANT_ITEM = register(PlayerItemEnchantEvent.class, "getEvent", "getEnchanter");

}
