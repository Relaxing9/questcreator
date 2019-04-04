package com.guillaumevdn.questcreator.module;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.event.Event;

/**
 * Represents an action that the player can't do
 */
public enum ForbiddenActionType {

	// types
	PLAYER_MOVE("PlayerMoveEvent"),
	PLAYER_ITEM_PICKUP("PlayerPickupItemEvent"),
	PLAYER_ITEM_DROP("PlayerDropItemEvent"),
	PLAYER_ITEM_ENCHANT("EnchantItemEvent"),
	PLAYER_ITEM_CONSUME("PlayerItemConsumeEvent"),
	PLAYER_BLOCK_PLACE("BlockPlaceEvent"),
	PLAYER_BLOCK_BREAK("BlockBreakEvent"),
	PLAYER_MOB_TAME("EntityTameEvent"),
	PLAYER_MOB_MOUNT("EntityMountEvent"),
	PLAYER_MOB_DISMOUNT("EntityDismountEvent"),
	PLAYER_MOB_SHEAR("PlayerShearEntityEvent"),
	PLAYER_CHAT("AsyncPlayerChatEvent"),
	PLAYER_COMMAND("PlayerCommandPreprocessEvent"),
	PLAYER_INTERACT("PlayerInteractEvent"),
	PLAYER_BED_ENTER("PlayerBedEnterEvent"),
	PLAYER_BED_LEAVE("PlayerBedLeaveEvent"),
	PLAYER_FISH("PlayerFishEvent"),
	PLAYER_VEHICLE_ENTER("VehicleEnterEvent"),
	PLAYER_VEHICLE_EXIT("VehicleExitEvent");

	// base
	private String id;
	private String eventClassName;

	private ForbiddenActionType(String eventClassName) {
		this.id = toString();
		this.eventClassName = eventClassName;
	}

	// get
	/**
	 * @return the forbidden type name
	 */
	public String getId() {
		return id;
	}

	/**
	 * @return the event class name
	 */
	public String getEventClassName() {
		return eventClassName;
	}

	@Override
	public String toString() {
		return getId();
	}

	// static fields and constructor
	private static final Map<String, ForbiddenActionType> byEventClassName;

	static {
		byEventClassName = new HashMap<String, ForbiddenActionType>();
		for (ForbiddenActionType type : values()) {
			byEventClassName.put(type.eventClassName, type);
		}
	}

	// static methods
	/**
	 * @param the event class
	 * @return the found quest forbidden type for the specified event class, or null if none found
	 */
	public static ForbiddenActionType getByEventClass(Class<? extends Event> eventClass) {
		return byEventClassName.get(eventClass.getSimpleName());
	}

}
