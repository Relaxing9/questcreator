package com.guillaumevdn.questcreator.module.object;

import java.lang.reflect.Constructor;
import java.util.List;

import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.ConfigData;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.util.ServerVersion;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.object.type.ObjectConditions;
import com.guillaumevdn.questcreator.module.object.type.ObjectDiverge;
import com.guillaumevdn.questcreator.module.object.type.ObjectDivergePhysical;
import com.guillaumevdn.questcreator.module.object.type.ObjectGroup;
import com.guillaumevdn.questcreator.module.object.type.ObjectNoAction;
import com.guillaumevdn.questcreator.module.object.type.ObjectRandom;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerAchievementAward;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerBedEnter;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerBedLeave;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerBlockBreak;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerBlockFire;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerBlockInteract;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerBlockPlace;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerBucketFill;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerButtonClick;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerChat;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerChatVariable;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerConnect;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerContainerManipulate;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerDie;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerDisconnect;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerElytraLand;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerEntityInteract;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerFallDistance;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerFish;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerFrostWalker;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerHealthGain;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerItemConsume;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerItemCraft;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerItemDrop;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerItemEnchant;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerItemFurnaceExtract;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerItemHas;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerItemPickup;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerJump;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerJumpHorse;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerLeverClick;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerLogStrip;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerMobDismount;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerMobKill;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerMobMount;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerMobShear;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerMobSpawnEgg;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerMobTame;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerNpcAttack;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerNpcInteract;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerPlayerKill;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerPortalEnter;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerPortalExit;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerPotionThrow;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerPressurePlateEnable;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerProjectileShoot;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerRespawn;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerSneak;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerSneakToggle;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerSprintDistance;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerTreeGrow;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerVehicleDistance;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerVehicleEnter;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerVehicleExit;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerVillagerTrade;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerWait;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerWalk;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerWalkDistance;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerXpBottleThrow;
import com.guillaumevdn.questcreator.module.object.type.player.ObjectPlayerXpGain;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerAchievementGive;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerActionList;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerActionbarSend;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerBlockPlace;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerCameraModeToggle;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerCheckpointCreate;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerCheckpointRestart;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerCommandsPerform;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerExplosionCreate;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerFireworkSpawn;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerItemsDrop;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerItemsGive;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerItemsRemove;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerJournalEntryAdd;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerJournalEntryRemove;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerLightningStrike;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerMobKill;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerMobSpawn;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerMobTeleport;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerMoneyChange;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerNpcHide;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerNpcMove;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerNpcMoveWait;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerNpcSetEquipment;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerNpcSetName;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerNpcSetSkin;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerNpcSetStatus;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerNpcSetTargetDistance;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerNpcShow;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerNpcTeleport;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerParticlesDisplay;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerPlayerClear;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerPlayerDamage;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerPlayerEffectsGive;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerPlayerEffectsRemove;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerPlayerTeleport;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerQuestPointsChange;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerTabChange;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerTitleSend;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerVariableChange;
import com.guillaumevdn.questcreator.module.object.type.server.ObjectServerXpChange;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation;
import com.guillaumevdn.questcreator.util.parseable.container.CPLocation.Need;

public final class QObjectType implements Comparable<QObjectType> {

	// special
	public static final QObjectType CONDITIONS = registerType("CONDITIONS", ObjectConditions.class, Category.SPECIAL, CPLocation.Need.OPTIONAL);
	public static final QObjectType DIVERGE = registerType("DIVERGE", ObjectDiverge.class, Category.SPECIAL, CPLocation.Need.USELESS);
	public static final QObjectType DIVERGE_PHYSICAL = registerType("DIVERGE_PHYSICAL", ObjectDivergePhysical.class, Category.SPECIAL, CPLocation.Need.USELESS);
	public static final QObjectType GROUP = registerType("GROUP", ObjectGroup.class, Category.SPECIAL, CPLocation.Need.USELESS);
	public static final QObjectType NO_ACTION = registerType("NO_ACTION", ObjectNoAction.class, Category.SPECIAL, CPLocation.Need.USELESS);
	public static final QObjectType RANDOM = registerType("RANDOM", ObjectRandom.class, Category.SPECIAL, CPLocation.Need.USELESS);

	// player
	public static final QObjectType PLAYER_ACHIEVEMENT_AWARD = registerType("PLAYER_ACHIEVEMENT_AWARD", ObjectPlayerAchievementAward.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_BED_ENTER = registerType("PLAYER_BED_ENTER", ObjectPlayerBedEnter.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_BED_LEAVE = registerType("PLAYER_BED_LEAVE", ObjectPlayerBedLeave.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_BLOCK_BREAK = registerType("PLAYER_BLOCK_BREAK", ObjectPlayerBlockBreak.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_BLOCK_FIRE = registerType("PLAYER_BLOCK_FIRE", ObjectPlayerBlockFire.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_BLOCK_INTERACT = registerType("PLAYER_BLOCK_INTERACT", ObjectPlayerBlockInteract.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_BLOCK_PLACE = registerType("PLAYER_BLOCK_PLACE", ObjectPlayerBlockPlace.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_BUCKET_FILL = registerType("PLAYER_BUCKET_FILL", ObjectPlayerBucketFill.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_BUTTON_CLICK = registerType("PLAYER_BUTTON_CLICK", ObjectPlayerButtonClick.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_CHAT = registerType("PLAYER_CHAT", ObjectPlayerChat.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_CHAT_VARIABLE = registerType("PLAYER_CHAT_VARIABLE", ObjectPlayerChatVariable.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_CONNECT = registerType("PLAYER_CONNECT", ObjectPlayerConnect.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_CONTAINER_MANIPULATE = registerType("PLAYER_CONTAINER_MANIPULATE", ObjectPlayerContainerManipulate.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_DIE = registerType("PLAYER_DIE", ObjectPlayerDie.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_DISCONNECT = registerType("PLAYER_DISCONNECT", ObjectPlayerDisconnect.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_ELYTRA_LAND = registerType("PLAYER_ELYTRA_LAND", ObjectPlayerElytraLand.class, Category.PLAYER, CPLocation.Need.OPTIONAL, ServerVersion.MC_1_9);
	public static final QObjectType PLAYER_ENTITY_INTERACT = registerType("PLAYER_ENTITY_INTERACT", ObjectPlayerEntityInteract.class, Category.PLAYER, Need.OPTIONAL);
	public static final QObjectType PLAYER_FALL_DISTANCE = registerType("PLAYER_FALL_DISTANCE", ObjectPlayerFallDistance.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_FISH = registerType("PLAYER_FISH", ObjectPlayerFish.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_FROST_WALKER = registerType("PLAYER_FROST_WALKER", ObjectPlayerFrostWalker.class, Category.PLAYER, CPLocation.Need.OPTIONAL, ServerVersion.MC_1_9);
	public static final QObjectType PLAYER_HEALTH_GAIN = registerType("PLAYER_HEALTH_GAIN", ObjectPlayerHealthGain.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_ITEM_CONSUME = registerType("PLAYER_ITEM_CONSUME", ObjectPlayerItemConsume.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_ITEM_CRAFT = registerType("PLAYER_ITEM_CRAFT", ObjectPlayerItemCraft.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_ITEM_DROP = registerType("PLAYER_ITEM_DROP", ObjectPlayerItemDrop.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_ITEM_ENCHANT = registerType("PLAYER_ITEM_ENCHANT", ObjectPlayerItemEnchant.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_ITEM_FURNACE_EXTRACT = registerType("PLAYER_ITEM_FURNACE_EXTRACT", ObjectPlayerItemFurnaceExtract.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_ITEM_PICKUP = registerType("PLAYER_ITEM_PICKUP", ObjectPlayerItemPickup.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_ITEM_HAS = registerType("PLAYER_ITEM_HAS", ObjectPlayerItemHas.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_JUMP = registerType("PLAYER_JUMP", ObjectPlayerJump.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_JUMP_HORSE = registerType("PLAYER_JUMP_HORSE", ObjectPlayerJumpHorse.class, Category.PLAYER, CPLocation.Need.OPTIONAL, ServerVersion.MC_1_9);
	public static final QObjectType PLAYER_LEVER_CLICK = registerType("PLAYER_LEVER_CLICK", ObjectPlayerLeverClick.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_LOG_STRIP = registerType("PLAYER_LOG_STRIP", ObjectPlayerLogStrip.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_MOB_DISMOUNT = registerType("PLAYER_MOB_DISMOUNT", ObjectPlayerMobDismount.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_MOB_KILL = registerType("PLAYER_MOB_KILL", ObjectPlayerMobKill.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_MOB_MOUNT = registerType("PLAYER_MOB_MOUNT", ObjectPlayerMobMount.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_MOB_SHEAR = registerType("PLAYER_MOB_SHEAR", ObjectPlayerMobShear.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_MOB_SPAWN_EGG = registerType("PLAYER_MOB_SPAWN_EGG", ObjectPlayerMobSpawnEgg.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_MOB_TAME = registerType("PLAYER_MOB_TAME", ObjectPlayerMobTame.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_NPC_ATTACK = registerType("PLAYER_NPC_ATTACK", ObjectPlayerNpcAttack.class, Category.PLAYER, Need.OPTIONAL, "ProtocolLib");
	public static final QObjectType PLAYER_NPC_INTERACT = registerType("PLAYER_NPC_INTERACT", ObjectPlayerNpcInteract.class, Category.PLAYER, Need.OPTIONAL, "ProtocolLib");
	public static final QObjectType PLAYER_PLAYER_KILL = registerType("PLAYER_PLAYER_KILL", ObjectPlayerPlayerKill.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_PORTAL_ENTER = registerType("PLAYER_PORTAL_ENTER", ObjectPlayerPortalEnter.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_PORTAL_EXIT = registerType("PLAYER_PORTAL_EXIT", ObjectPlayerPortalExit.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_POTION_THROW = registerType("PLAYER_POTION_THROW", ObjectPlayerPotionThrow.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_PRESSURE_PLATE_ENABLE = registerType("PLAYER_PRESSURE_PLATE_ENABLE", ObjectPlayerPressurePlateEnable.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_PROJECTILE_SHOOT = registerType("PLAYER_PROJECTILE_SHOOT", ObjectPlayerProjectileShoot.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_RESPAWN = registerType("PLAYER_RESPAWN", ObjectPlayerRespawn.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_SNEAK = registerType("PLAYER_SNEAK", ObjectPlayerSneak.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_SNEAK_TOGGLE = registerType("PLAYER_SNEAK_TOGGLE", ObjectPlayerSneakToggle.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_SPRINT_DISTANCE = registerType("PLAYER_SPRINT_DISTANCE", ObjectPlayerSprintDistance.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_TREE_GROW = registerType("PLAYER_TREE_GROW", ObjectPlayerTreeGrow.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_VEHICLE_DISTANCE = registerType("PLAYER_VEHICLE_DISTANCE", ObjectPlayerVehicleDistance.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_VEHICLE_ENTER = registerType("PLAYER_VEHICLE_ENTER", ObjectPlayerVehicleEnter.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_VEHICLE_EXIT = registerType("PLAYER_VEHICLE_EXIT", ObjectPlayerVehicleExit.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_VILLAGER_TRADE = registerType("PLAYER_VILLAGER_TRADE", ObjectPlayerVillagerTrade.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_WAIT = registerType("PLAYER_WAIT", ObjectPlayerWait.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_WALK = registerType("PLAYER_WALK", ObjectPlayerWalk.class, Category.PLAYER, CPLocation.Need.REQUIRED);
	public static final QObjectType PLAYER_WALK_DISTANCE = registerType("PLAYER_WALK_DISTANCE", ObjectPlayerWalkDistance.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_XP_BOTTLE_THROW = registerType("PLAYER_XP_BOTTLE_THROW", ObjectPlayerXpBottleThrow.class, Category.PLAYER, CPLocation.Need.OPTIONAL);
	public static final QObjectType PLAYER_XP_GAIN = registerType("PLAYER_XP_GAIN", ObjectPlayerXpGain.class, Category.PLAYER, CPLocation.Need.OPTIONAL);

	// server
	public static final QObjectType SERVER_ACHIEVEMENT_GIVE = registerType("SERVER_ACHIEVEMENT_GIVE", ObjectServerAchievementGive.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_ACTIONBAR_SEND = registerType("SERVER_ACTIONBAR_SEND", ObjectServerActionbarSend.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_ACTION_LIST = registerType("SERVER_ACTION_LIST", ObjectServerActionList.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_BLOCK_PLACE = registerType("SERVER_BLOCK_PLACE", ObjectServerBlockPlace.class, Category.SERVER, CPLocation.Need.REQUIRED);
	public static final QObjectType SERVER_CAMERA_MODE_TOGGLE = registerType("SERVER_CAMERA_MODE_TOGGLE", ObjectServerCameraModeToggle.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_CHECKPOINT_CREATE = registerType("SERVER_CHECKPOINT_CREATE", ObjectServerCheckpointCreate.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_CHECKPOINT_RESTART = registerType("SERVER_CHECKPOINT_RESTART", ObjectServerCheckpointRestart.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_COMMANDS_PERFORM = registerType("SERVER_COMMANDS_PERFORM", ObjectServerCommandsPerform.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_EXPLOSION_CREATE = registerType("SERVER_EXPLOSION_CREATE", ObjectServerExplosionCreate.class, Category.SERVER, CPLocation.Need.REQUIRED);
	public static final QObjectType SERVER_FIREWORK_SPAWN = registerType("SERVER_FIREWORK_SPAWN", ObjectServerFireworkSpawn.class, Category.SERVER, CPLocation.Need.REQUIRED);
	public static final QObjectType SERVER_ITEMS_DROP = registerType("SERVER_ITEMS_DROP", ObjectServerItemsDrop.class, Category.SERVER, CPLocation.Need.REQUIRED);
	public static final QObjectType SERVER_ITEMS_GIVE = registerType("SERVER_ITEMS_GIVE", ObjectServerItemsGive.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_ITEMS_REMOVE = registerType("SERVER_ITEMS_REMOVE", ObjectServerItemsRemove.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_JOURNAL_ENTRY_ADD = registerType("SERVER_JOURNAL_ENTRY_ADD", ObjectServerJournalEntryAdd.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_JOURNAL_ENTRY_REMOVE = registerType("SERVER_JOURNAL_ENTRY_REMOVE", ObjectServerJournalEntryRemove.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_LIGHTNING_STRIKE = registerType("SERVER_LIGHTNING_STRIKE", ObjectServerLightningStrike.class, Category.SERVER, CPLocation.Need.REQUIRED);
	public static final QObjectType SERVER_MOB_KILL = registerType("SERVER_MOB_KILL", ObjectServerMobKill.class, Category.SERVER, CPLocation.Need.REQUIRED);
	public static final QObjectType SERVER_MOB_SPAWN = registerType("SERVER_MOB_SPAWN", ObjectServerMobSpawn.class, Category.SERVER, CPLocation.Need.REQUIRED);
	public static final QObjectType SERVER_MOB_TELEPORT = registerType("SERVER_MOB_TELEPORT", ObjectServerMobTeleport.class, Category.SERVER, CPLocation.Need.REQUIRED);
	public static final QObjectType SERVER_MONEY_CHANGE = registerType("SERVER_MONEY_CHANGE", ObjectServerMoneyChange.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_NPC_HIDE = registerType("SERVER_NPC_HIDE", ObjectServerNpcHide.class, Category.SERVER, CPLocation.Need.USELESS, "ProtocolLib");
	public static final QObjectType SERVER_NPC_MOVE = registerType("SERVER_NPC_MOVE", ObjectServerNpcMove.class, Category.SERVER, CPLocation.Need.REQUIRED, "ProtocolLib");
	public static final QObjectType SERVER_NPC_MOVE_WAIT = registerType("SERVER_NPC_MOVE_WAIT", ObjectServerNpcMoveWait.class, Category.SERVER, CPLocation.Need.REQUIRED, "ProtocolLib");
	public static final QObjectType SERVER_NPC_SET_EQUIPMENT = registerType("SERVER_NPC_SET_EQUIPMENT", ObjectServerNpcSetEquipment.class, Category.SERVER, CPLocation.Need.USELESS, "ProtocolLib");
	public static final QObjectType SERVER_NPC_SET_NAME = registerType("SERVER_NPC_SET_NAME", ObjectServerNpcSetName.class, Category.SERVER, CPLocation.Need.USELESS, "ProtocolLib");
	public static final QObjectType SERVER_NPC_SET_SKIN = registerType("SERVER_NPC_SET_SKIN", ObjectServerNpcSetSkin.class, Category.SERVER, CPLocation.Need.USELESS, "ProtocolLib");
	public static final QObjectType SERVER_NPC_SET_STATUS = registerType("SERVER_NPC_SET_STATUS", ObjectServerNpcSetStatus.class, Category.SERVER, CPLocation.Need.USELESS, "ProtocolLib");
	public static final QObjectType SERVER_NPC_SET_TARGET_DISTANCE = registerType("SERVER_NPC_SET_TARGET_DISTANCE", ObjectServerNpcSetTargetDistance.class, Category.SERVER, CPLocation.Need.USELESS, "ProtocolLib");
	public static final QObjectType SERVER_NPC_SHOW = registerType("SERVER_NPC_SHOW", ObjectServerNpcShow.class, Category.SERVER, CPLocation.Need.USELESS, "ProtocolLib");
	public static final QObjectType SERVER_NPC_TELEPORT = registerType("SERVER_NPC_TELEPORT", ObjectServerNpcTeleport.class, Category.SERVER, CPLocation.Need.REQUIRED, "ProtocolLib");
	public static final QObjectType SERVER_PARTICLES_DISPLAY = registerType("SERVER_PARTICLES_DISPLAY", ObjectServerParticlesDisplay.class, Category.SERVER, CPLocation.Need.REQUIRED);
	public static final QObjectType SERVER_PLAYER_CLEAR = registerType("SERVER_PLAYER_CLEAR", ObjectServerPlayerClear.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_PLAYER_DAMAGE = registerType("SERVER_PLAYER_DAMAGE", ObjectServerPlayerDamage.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_PLAYER_EFFECTS_GIVE = registerType("SERVER_PLAYER_EFFECTS_GIVE", ObjectServerPlayerEffectsGive.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_PLAYER_EFFECTS_REMOVE = registerType("SERVER_PLAYER_EFFECTS_REMOVE", ObjectServerPlayerEffectsRemove.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_PLAYER_TELEPORT = registerType("SERVER_PLAYER_TELEPORT", ObjectServerPlayerTeleport.class, Category.SERVER, CPLocation.Need.REQUIRED);
	public static final QObjectType SERVER_QUEST_POINTS_CHANGE = registerType("SERVER_QUEST_POINTS_CHANGE", ObjectServerQuestPointsChange.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_TAB_CHANGE = registerType("SERVER_TAB_CHANGE", ObjectServerTabChange.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_TITLE_SEND = registerType("SERVER_TITLE_SEND", ObjectServerTitleSend.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_VARIABLE_CHANGE = registerType("SERVER_VARIABLE_CHANGE", ObjectServerVariableChange.class, Category.SERVER, CPLocation.Need.USELESS);
	public static final QObjectType SERVER_XP_CHANGE = registerType("SERVER_XP_CHANGE", ObjectServerXpChange.class, Category.SERVER, CPLocation.Need.USELESS);

	// registration
	public static QObjectType registerType(String id, Class<? extends QObject> objectClass, Category category, CPLocation.Need locationNeed) {
		return registerType(id, objectClass, category, locationNeed, ServerVersion.UNSUPPORTED, ServerVersion.HIGHEST);
	}

	public static QObjectType registerType(String id, Class<? extends QObject> objectClass, Category category, CPLocation.Need locationNeed, String... requiredPlugins) {
		return registerType(id, objectClass, category, locationNeed, ServerVersion.UNSUPPORTED, ServerVersion.HIGHEST, requiredPlugins);
	}

	public static QObjectType registerType(String id, Class<? extends QObject> objectClass, Category category, CPLocation.Need locationNeed, ServerVersion minVersion, String... requiredPlugins) {
		return registerType(id, objectClass, category, locationNeed, minVersion, ServerVersion.HIGHEST, requiredPlugins);
	}

	public static QObjectType registerType(String id, Class<? extends QObject> objectClass, Category category, CPLocation.Need locationNeed, ServerVersion minVersion, ServerVersion maxVersion, String... requiredPlugins) {
		id = id.toUpperCase();
		QObjectType type = new QObjectType(id, objectClass, category, locationNeed, minVersion, maxVersion, requiredPlugins);
		QuestCreator.inst().getModuleManager().getQuestObjectTypes().put(id, type);
		return type;
	}

	public static QObjectType valueOf(String id) {
		return QuestCreator.inst().getModuleManager().getQuestObjectTypes().get(id.toUpperCase());
	}

	public static List<QObjectType> values() {
		return Utils.asList(QuestCreator.inst().getModuleManager().getQuestObjectTypes().values());
	}

	// base
	private String id;
	private Class<? extends QObject> objectClass;
	private Category category;
	private CPLocation.Need locationNeed;
	private ServerVersion minVersion, maxVersion;
	private List<String> requiredPlugins;

	private QObjectType(String id, Class<? extends QObject> objectClass, Category category, CPLocation.Need locationNeed, ServerVersion minVersion, ServerVersion maxVersion, String... requiredPlugins) {
		this.id = id;
		this.objectClass = objectClass;
		this.category = category;
		this.locationNeed = locationNeed;
		this.minVersion = minVersion;
		this.maxVersion = maxVersion;
		this.requiredPlugins = requiredPlugins == null ? Utils.emptyList() : Utils.asList(requiredPlugins);
	}

	// get
	public String getId() {
		return id;
	}

	public Class<? extends QObject> getObjectClass() {
		return objectClass;
	}

	public Category getCategory() {
		return category;
	}

	public boolean isPlayerRunObject() {
		return category.equals(Category.PLAYER) || equals(DIVERGE) || equals(DIVERGE_PHYSICAL);
	}
	
	public boolean showActionbar() {
		return category.equals(Category.PLAYER) || equals(DIVERGE) || equals(DIVERGE_PHYSICAL) || equals(CONDITIONS);
	}

	public CPLocation.Need getLocationNeed() {
		return locationNeed;
	}

	public ServerVersion getMinVersion() {
		return minVersion;
	}

	public ServerVersion getMaxVersion() {
		return maxVersion;
	}

	public List<String> getRequiredPlugins() {
		return requiredPlugins;
	}

	// methods
	/**
	 * Unregister the object type
	 * @return null
	 */
	public QObjectType unregister() {
		QuestCreator.inst().getModuleManager().getQuestObjectTypes().remove(id.toUpperCase());
		return null;
	}

	public QObject createNew(String id, Parseable parent, ConfigData data, boolean loadOrSave, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription, boolean silentLogError) {
		// invalid version
		if (!ServerVersion.CURRENT.isAtLeast(getMinVersion())) {
			data.log("quest object type " + getId() + " requires at least server version " + getMinVersion().getName());
			return null;
		}
		if (!ServerVersion.CURRENT.isOrLess(getMaxVersion())) {
			data.log("quest object type " + getId() + " supports at max server version " + getMaxVersion().getName());
			return null;
		}
		// invalid plugins
		for (String requiredPlugin : this.getRequiredPlugins()) {
			if (!Utils.isPluginEnabled(requiredPlugin)) {
				data.log("quest object type " + getId() + " requires plugin " + requiredPlugin + " to be enabled");
				return null;
			}
		}
		// create
		try {
			// create instance
			Constructor<? extends QObject> constructor = getObjectClass().getConstructor(String.class, Parseable.class, boolean.class, int.class, Mat.class, List.class);
			QObject component = constructor.newInstance(id, parent, mandatory, editorSlot, editorIcon, editorDescription);
			// load or save data
			if (loadOrSave) {
				component.load(data);
			} else {
				component.save(data);
			}
			// return
			return component;
		}
		// couldn't create
		catch (Throwable exception) {
			if (data != null) data.log("unknown error when creating quest object " + id + " (" + getObjectClass().getName() + ") with type " + getId());
			if (!silentLogError) exception.printStackTrace();
			return null;
		}
	}

	// overriden methods
	@Override
	public boolean equals(Object obj) {
		return Utils.instanceOf(obj, QObjectType.class) && getId().equalsIgnoreCase(((QObjectType) obj).getId());
	}

	@Override
	public String toString() {
		return getId();
	}

	@Override
	public int compareTo(QObjectType o) {
		return String.CASE_INSENSITIVE_ORDER.compare(getId(), o.getId());
	}

	// category
	public static enum Category {
		SPECIAL, PLAYER, SERVER;
	}

}
