package com.guillaumevdn.questcreator.lib.object.type;

import com.guillaumevdn.gcore.lib.compatibility.Version;
import com.guillaumevdn.gcore.lib.element.struct.container.typable.TypableElementTypes;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.lib.object.type.player.TypePlayerAchievementAward;
import com.guillaumevdn.questcreator.lib.object.type.player.TypePlayerChat;
import com.guillaumevdn.questcreator.lib.object.type.player.TypePlayerConnect;
import com.guillaumevdn.questcreator.lib.object.type.player.TypePlayerDisconnect;
import com.guillaumevdn.questcreator.lib.object.type.player.TypePlayerRespawn;
import com.guillaumevdn.questcreator.lib.object.type.player.TypePlayerWait;
import com.guillaumevdn.questcreator.lib.object.type.player.block.TypePlayerBlockFarm;
import com.guillaumevdn.questcreator.lib.object.type.player.block.TypePlayerBlockFrostWalk;
import com.guillaumevdn.questcreator.lib.object.type.player.block.TypePlayerBlocksBoneMeal;
import com.guillaumevdn.questcreator.lib.object.type.player.block.TypePlayerBlocksBreak;
import com.guillaumevdn.questcreator.lib.object.type.player.block.TypePlayerBlocksIgnite;
import com.guillaumevdn.questcreator.lib.object.type.player.block.TypePlayerBlocksInteract;
import com.guillaumevdn.questcreator.lib.object.type.player.block.TypePlayerBlocksPlace;
import com.guillaumevdn.questcreator.lib.object.type.player.block.TypePlayerBlocksStrip;
import com.guillaumevdn.questcreator.lib.object.type.player.block.TypePlayerMakePaths;
import com.guillaumevdn.questcreator.lib.object.type.player.block.TypePlayerSpawnerPlace;
import com.guillaumevdn.questcreator.lib.object.type.player.block.TypePlayerTreeGrow;
import com.guillaumevdn.questcreator.lib.object.type.player.entity.TypePlayerEntitiesBreed;
import com.guillaumevdn.questcreator.lib.object.type.player.entity.TypePlayerEntitiesCatch;
import com.guillaumevdn.questcreator.lib.object.type.player.entity.TypePlayerEntitiesDamage;
import com.guillaumevdn.questcreator.lib.object.type.player.entity.TypePlayerEntitiesDeathNearby;
import com.guillaumevdn.questcreator.lib.object.type.player.entity.TypePlayerEntitiesDismount;
import com.guillaumevdn.questcreator.lib.object.type.player.entity.TypePlayerEntitiesGetDamaged;
import com.guillaumevdn.questcreator.lib.object.type.player.entity.TypePlayerEntitiesInteract;
import com.guillaumevdn.questcreator.lib.object.type.player.entity.TypePlayerEntitiesKill;
import com.guillaumevdn.questcreator.lib.object.type.player.entity.TypePlayerEntitiesMount;
import com.guillaumevdn.questcreator.lib.object.type.player.entity.TypePlayerEntitiesShear;
import com.guillaumevdn.questcreator.lib.object.type.player.entity.TypePlayerEntitiesSpawn;
import com.guillaumevdn.questcreator.lib.object.type.player.entity.TypePlayerEntitiesTame;
import com.guillaumevdn.questcreator.lib.object.type.player.entity.TypePlayerTurtlesBreed;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsAcquire;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsBrew;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsConsume;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsContainerPut;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsContainerTake;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsCraft;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsDrop;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsEnchant;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsFish;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsInteract;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsMelt;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsPickup;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsRepair;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsRequire;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsThrow;
import com.guillaumevdn.questcreator.lib.object.type.player.item.TypePlayerItemsTrade;
import com.guillaumevdn.questcreator.lib.object.type.player.move.TypePlayerElytraFlyDistance;
import com.guillaumevdn.questcreator.lib.object.type.player.move.TypePlayerElytraLand;
import com.guillaumevdn.questcreator.lib.object.type.player.move.TypePlayerFallDistance;
import com.guillaumevdn.questcreator.lib.object.type.player.move.TypePlayerHorseJump;
import com.guillaumevdn.questcreator.lib.object.type.player.move.TypePlayerJump;
import com.guillaumevdn.questcreator.lib.object.type.player.move.TypePlayerMove;
import com.guillaumevdn.questcreator.lib.object.type.player.move.TypePlayerMoveByFootDistance;
import com.guillaumevdn.questcreator.lib.object.type.player.move.TypePlayerPosition;
import com.guillaumevdn.questcreator.lib.object.type.player.move.TypePlayerSprintDistance;
import com.guillaumevdn.questcreator.lib.object.type.player.move.TypePlayerSwimDistance;
import com.guillaumevdn.questcreator.lib.object.type.player.move.TypePlayerVehicleDistance;
import com.guillaumevdn.questcreator.lib.object.type.player.move.TypePlayerWalkDistance;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerBedEnter;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerBedLeave;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerBucketFill;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerBurn;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerDie;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerGainHealth;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerGainXP;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerPortalEnter;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerPortalLeave;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerShootProjectile;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerSneak;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerTakeDamage;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerToggleSneak;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerVehicleEnter;
import com.guillaumevdn.questcreator.lib.object.type.player.physical.TypePlayerVehicleLeave;
import com.guillaumevdn.questcreator.lib.object.type.server.TypeServerAchievementAward;
import com.guillaumevdn.questcreator.lib.object.type.server.TypeServerCameraModeToggle;
import com.guillaumevdn.questcreator.lib.object.type.server.TypeServerCommandsPerform;
import com.guillaumevdn.questcreator.lib.object.type.server.actions.TypeServerActions;
import com.guillaumevdn.questcreator.lib.object.type.server.entity.TypeServerEntitiesDamage;
import com.guillaumevdn.questcreator.lib.object.type.server.entity.TypeServerEntitiesKill;
import com.guillaumevdn.questcreator.lib.object.type.server.entity.TypeServerEntitiesKillLinked;
import com.guillaumevdn.questcreator.lib.object.type.server.entity.TypeServerEntitiesSpawn;
import com.guillaumevdn.questcreator.lib.object.type.server.entity.TypeServerEntitiesTeleport;
import com.guillaumevdn.questcreator.lib.object.type.server.item.TypeServerItemsClear;
import com.guillaumevdn.questcreator.lib.object.type.server.item.TypeServerItemsDrop;
import com.guillaumevdn.questcreator.lib.object.type.server.item.TypeServerItemsGive;
import com.guillaumevdn.questcreator.lib.object.type.server.item.TypeServerItemsModify;
import com.guillaumevdn.questcreator.lib.object.type.server.item.TypeServerItemsTake;
import com.guillaumevdn.questcreator.lib.object.type.server.logic.TypeServerLogicModelVariable;
import com.guillaumevdn.questcreator.lib.object.type.server.logic.TypeServerLogicMoney;
import com.guillaumevdn.questcreator.lib.object.type.server.logic.TypeServerLogicPoints;
import com.guillaumevdn.questcreator.lib.object.type.server.logic.TypeServerLogicServerVariable;
import com.guillaumevdn.questcreator.lib.object.type.server.logic.TypeServerLogicVariable;
import com.guillaumevdn.questcreator.lib.object.type.server.logic.TypeServerLogicXP;
import com.guillaumevdn.questcreator.lib.object.type.server.physical.TypeServerBlocksPlace;
import com.guillaumevdn.questcreator.lib.object.type.server.physical.TypeServerExplosionsCreate;
import com.guillaumevdn.questcreator.lib.object.type.server.physical.TypeServerFireworksLaunch;
import com.guillaumevdn.questcreator.lib.object.type.server.physical.TypeServerLightningStrike;
import com.guillaumevdn.questcreator.lib.object.type.server.physical.TypeServerPlayerDamage;
import com.guillaumevdn.questcreator.lib.object.type.server.physical.TypeServerPlayerEffectsGive;
import com.guillaumevdn.questcreator.lib.object.type.server.physical.TypeServerPlayerEffectsRemove;
import com.guillaumevdn.questcreator.lib.object.type.server.physical.TypeServerPlayerTeleport;
import com.guillaumevdn.questcreator.lib.object.type.special.TypeConditionsSwitch;
import com.guillaumevdn.questcreator.lib.object.type.special.TypeGroup;
import com.guillaumevdn.questcreator.lib.object.type.special.TypeLogicSwitch;
import com.guillaumevdn.questcreator.lib.object.type.special.TypeNone;
import com.guillaumevdn.questcreator.lib.object.type.special.TypeRandom;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.chat.TypeDivergeChat;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.gui.TypeDivergeGUI;
import com.guillaumevdn.questcreator.lib.object.type.special.diverge.objects.TypeDivergeObjects;

/**
 * @author GuillaumeVDN
 */
public final class QuestObjectTypes extends TypableElementTypes<QuestObjectType> {

	public QuestObjectTypes() {
		super(QuestObjectType.class);
	}

	// ----- special
	public final TypeNone 							NONE 							= register(new TypeNone("NONE"));
	public final TypeGroup 							GROUP							= register(new TypeGroup("GROUP"));
	public final TypeRandom 						RANDOM							= register(new TypeRandom("RANDOM"));
	public final TypeConditionsSwitch 				CONDITIONS_SWITCH				= register(new TypeConditionsSwitch("CONDITIONS_SWITCH"));
	public final TypeLogicSwitch 					LOGIC_SWITCH					= register(new TypeLogicSwitch("LOGIC_SWITCH"));
	public final TypeDivergeChat 					DIVERGE_CHAT 					= register(new TypeDivergeChat("DIVERGE_CHAT"));
	public final TypeDivergeGUI 					DIVERGE_GUI 					= register(new TypeDivergeGUI("DIVERGE_GUI"));
	public final TypeDivergeObjects					DIVERGE_OBJECTS					= register(new TypeDivergeObjects("DIVERGE_OBJECTS"));

	// ----- player
	public final TypePlayerAchievementAward			PLAYER_ACHIEVEMENT_AWARD		= Version.ATLEAST_1_15 ? null : register(new TypePlayerAchievementAward("PLAYER_ACHIEVEMENT_AWARD"));
	public final TypePlayerChat						PLAYER_CHAT						= register(new TypePlayerChat("PLAYER_CHAT"));
	public final TypePlayerConnect					PLAYER_CONNECT					= register(new TypePlayerConnect("PLAYER_CONNECT"));
	public final TypePlayerDisconnect				PLAYER_DISCONNECT				= register(new TypePlayerDisconnect("PLAYER_DISCONNECT"));
	public final TypePlayerRespawn					PLAYER_RESPAWN					= register(new TypePlayerRespawn("PLAYER_RESPAWN"));
	public final TypePlayerWait						PLAYER_WAIT						= register(new TypePlayerWait("PLAYER_WAIT"));

	// ----- player : block
	public final TypePlayerBlockFarm				PLAYER_BLOCK_FARM				= register(new TypePlayerBlockFarm("PLAYER_BLOCK_FARM"));
	public final TypePlayerBlockFrostWalk			PLAYER_BLOCK_FROST_WALK			= !Version.ATLEAST_1_9 ? null : register(new TypePlayerBlockFrostWalk("PLAYER_BLOCK_FROST_WALK"));
	public final TypePlayerBlocksBoneMeal			PLAYER_BLOCKS_BONE_MEAL			= register(new TypePlayerBlocksBoneMeal("PLAYER_BLOCKS_BONE_MEAL"));
	public final TypePlayerBlocksBreak				PLAYER_BLOCKS_BREAK				= register(new TypePlayerBlocksBreak("PLAYER_BLOCKS_BREAK"));
	public final TypePlayerBlocksIgnite				PLAYER_BLOCKS_IGNITE			= register(new TypePlayerBlocksIgnite("PLAYER_BLOCKS_IGNITE"));
	public final TypePlayerBlocksInteract			PLAYER_BLOCKS_INTERACT			= register(new TypePlayerBlocksInteract("PLAYER_BLOCKS_INTERACT"));
	public final TypePlayerBlocksPlace				PLAYER_BLOCKS_PLACE				= register(new TypePlayerBlocksPlace("PLAYER_BLOCKS_PLACE"));
	public final TypePlayerBlocksStrip				PLAYER_BLOCKS_STRIP				= !Version.ATLEAST_1_13 ? null : register(new TypePlayerBlocksStrip("PLAYER_BLOCKS_STRIP"));
	public final TypePlayerMakePaths				PLAYER_MAKE_PATHS				= !Version.ATLEAST_1_9 ? null : register(new TypePlayerMakePaths("PLAYER_MAKE_PATHS"));
	public final TypePlayerSpawnerPlace				PLAYER_SPAWNER_PLACE			= register(new TypePlayerSpawnerPlace("PLAYER_SPAWNER_PLACE"));
	public final TypePlayerTreeGrow					PLAYER_TREE_GROW				= register(new TypePlayerTreeGrow("PLAYER_TREE_GROW"));

	// ----- player : entities
	public final TypePlayerEntitiesBreed			PLAYER_ENTITIES_BREED			= !Version.ATLEAST_1_9 ? null : register(new TypePlayerEntitiesBreed("PLAYER_ENTITIES_BREED"));
	public final TypePlayerEntitiesInteract			PLAYER_ENTITIES_INTERACT		= register(new TypePlayerEntitiesInteract("PLAYER_ENTITIES_INTERACT"));
	public final TypePlayerEntitiesCatch			PLAYER_ENTITIES_CATCH			= register(new TypePlayerEntitiesCatch("PLAYER_ENTITIES_CATCH"));
	public final TypePlayerEntitiesDamage			PLAYER_ENTITIES_DAMAGE			= register(new TypePlayerEntitiesDamage("PLAYER_ENTITIES_DAMAGE"));
	public final TypePlayerEntitiesDeathNearby		PLAYER_ENTITIES_DEATH_NEARBY	= register(new TypePlayerEntitiesDeathNearby("PLAYER_ENTITIES_DEATH_NEARBY"));
	public final TypePlayerEntitiesDismount			PLAYER_ENTITIES_DISMOUNT		= register(new TypePlayerEntitiesDismount("PLAYER_ENTITIES_DISMOUNT"));
	public final TypePlayerEntitiesGetDamaged		PLAYER_ENTITIES_GET_DAMAGED		= register(new TypePlayerEntitiesGetDamaged("PLAYER_ENTITIES_GET_DAMAGED"));
	public final TypePlayerEntitiesKill				PLAYER_ENTITIES_KILL			= register(new TypePlayerEntitiesKill("PLAYER_ENTITIES_KILL"));
	public final TypePlayerEntitiesMount			PLAYER_ENTITIES_MOUNT			= register(new TypePlayerEntitiesMount("PLAYER_ENTITIES_MOUNT"));
	public final TypePlayerEntitiesShear			PLAYER_ENTITIES_SHEAR			= register(new TypePlayerEntitiesShear("PLAYER_ENTITIES_SHEAR"));
	public final TypePlayerEntitiesSpawn			PLAYER_ENTITIES_SPAWN			= register(new TypePlayerEntitiesSpawn("PLAYER_ENTITIES_SPAWN"));
	public final TypePlayerEntitiesTame				PLAYER_ENTITIES_TAME			= register(new TypePlayerEntitiesTame("PLAYER_ENTITIES_TAME"));
	public final TypePlayerTurtlesBreed				PLAYER_TURTLES_BREED			= !Version.ATLEAST_1_13 ? null : register(new TypePlayerTurtlesBreed("PLAYER_TURTLES_BREED"));

	// ----- player : items
	public final TypePlayerItemsAcquire				PLAYER_ITEMS_ACQUIRE			= register(new TypePlayerItemsAcquire("PLAYER_ITEMS_ACQUIRE"));
	public final TypePlayerItemsBrew				PLAYER_ITEMS_BREW				= register(new TypePlayerItemsBrew("PLAYER_ITEMS_BREW"));
	public final TypePlayerItemsConsume				PLAYER_ITEMS_CONSUME			= register(new TypePlayerItemsConsume("PLAYER_ITEMS_CONSUME"));
	public final TypePlayerItemsContainerPut		PLAYER_ITEMS_CONTAINER_PUT		= register(new TypePlayerItemsContainerPut("PLAYER_ITEMS_CONTAINER_PUT"));
	public final TypePlayerItemsContainerTake		PLAYER_ITEMS_CONTAINER_TAKE		= register(new TypePlayerItemsContainerTake("PLAYER_ITEMS_CONTAINER_TAKE"));
	public final TypePlayerItemsCraft				PLAYER_ITEMS_CRAFT				= register(new TypePlayerItemsCraft("PLAYER_ITEMS_CRAFT"));
	public final TypePlayerItemsFish				PLAYER_ITEMS_FISH				= register(new TypePlayerItemsFish("PLAYER_ITEMS_FISH"));
	public final TypePlayerItemsInteract			PLAYER_ITEMS_INTERACT			= register(new TypePlayerItemsInteract("PLAYER_ITEMS_INTERACT"));
	public final TypePlayerItemsMelt				PLAYER_ITEMS_MELT				= register(new TypePlayerItemsMelt("PLAYER_ITEMS_MELT"));
	public final TypePlayerItemsDrop				PLAYER_ITEMS_DROP				= register(new TypePlayerItemsDrop("PLAYER_ITEMS_DROP"));
	public final TypePlayerItemsEnchant				PLAYER_ITEMS_ENCHANT			= register(new TypePlayerItemsEnchant("PLAYER_ITEMS_ENCHANT"));
	public final TypePlayerItemsPickup				PLAYER_ITEMS_PICKUP				= register(new TypePlayerItemsPickup("PLAYER_ITEMS_PICKUP"));
	public final TypePlayerItemsRepair				PLAYER_ITEMS_REPAIR				= register(new TypePlayerItemsRepair("PLAYER_ITEMS_REPAIR"));
	public final TypePlayerItemsRequire				PLAYER_ITEMS_REQUIRE			= register(new TypePlayerItemsRequire("PLAYER_ITEMS_REQUIRE"));
	public final TypePlayerItemsThrow				PLAYER_ITEMS_THROW				= register(new TypePlayerItemsThrow("PLAYER_ITEMS_THROW"));
	public final TypePlayerItemsTrade				PLAYER_ITEMS_TRADE				= register(new TypePlayerItemsTrade("PLAYER_ITEMS_TRADE"));

	// ----- player : move
	public final TypePlayerElytraFlyDistance		PLAYER_ELYTRA_FLY_DISTANCE		= !Version.ATLEAST_1_9 ? null : register(new TypePlayerElytraFlyDistance("PLAYER_ELYTRA_FLY_DISTANCE"));
	public final TypePlayerElytraLand				PLAYER_ELYTRA_LAND				= !Version.ATLEAST_1_9 ? null : register(new TypePlayerElytraLand("PLAYER_ELYTRA_LAND"));
	public final TypePlayerFallDistance				PLAYER_FALL_DISTANCE			= register(new TypePlayerFallDistance("PLAYER_FALL_DISTANCE"));
	public final TypePlayerHorseJump				PLAYER_HORSE_JUMP				= register(new TypePlayerHorseJump("PLAYER_HORSE_JUMP"));
	public final TypePlayerJump						PLAYER_JUMP						= register(new TypePlayerJump("PLAYER_JUMP"));
	public final TypePlayerMove						PLAYER_MOVE						= register(new TypePlayerMove("PLAYER_MOVE"));
	public final TypePlayerMoveByFootDistance		PLAYER_MOVE_BY_FOOT_DISTANCE	= register(new TypePlayerMoveByFootDistance("PLAYER_MOVE_BY_FOOT_DISTANCE"));
	public final TypePlayerPosition					PLAYER_POSITION					= register(new TypePlayerPosition("PLAYER_POSITION"));
	public final TypePlayerSprintDistance			PLAYER_SPRINT_DISTANCE			= register(new TypePlayerSprintDistance("PLAYER_SPRINT_DISTANCE"));
	public final TypePlayerSwimDistance				PLAYER_SWIM_DISTANCE			= register(new TypePlayerSwimDistance("PLAYER_SWIM_DISTANCE"));
	public final TypePlayerVehicleDistance			PLAYER_VEHICLE_DISTANCE			= register(new TypePlayerVehicleDistance("PLAYER_VEHICLE_DISTANCE"));
	public final TypePlayerWalkDistance				PLAYER_WALK_DISTANCE			= register(new TypePlayerWalkDistance("PLAYER_WALK_DISTANCE"));

	// ----- player : physical
	public final TypePlayerBedEnter					PLAYER_BED_ENTER				= register(new TypePlayerBedEnter("PLAYER_BED_ENTER"));
	public final TypePlayerBedLeave					PLAYER_BED_LEAVE				= register(new TypePlayerBedLeave("PLAYER_BED_LEAVE"));
	public final TypePlayerBucketFill				PLAYER_BUCKET_FILL				= register(new TypePlayerBucketFill("PLAYER_BUCKET_FILL"));
	public final TypePlayerBurn						PLAYER_BURN						= register(new TypePlayerBurn("PLAYER_BURN"));
	public final TypePlayerDie						PLAYER_DIE						= register(new TypePlayerDie("PLAYER_DIE"));
	public final TypePlayerGainHealth				PLAYER_GAIN_HEALTH				= register(new TypePlayerGainHealth("PLAYER_GAIN_HEALTH"));
	public final TypePlayerGainXP					PLAYER_GAIN_XP					= register(new TypePlayerGainXP("PLAYER_GAIN_XP"));
	public final TypePlayerPortalEnter				PLAYER_PORTAL_ENTER				= register(new TypePlayerPortalEnter("PLAYER_PORTAL_ENTER"));
	public final TypePlayerPortalLeave				PLAYER_PORTAL_LEAVE				= register(new TypePlayerPortalLeave("PLAYER_PORTAL_LEAVE"));
	public final TypePlayerShootProjectile			PLAYER_SHOOT_PROJECTILE			= register(new TypePlayerShootProjectile("PLAYER_SHOOT_PROJECTILE"));
	public final TypePlayerSneak					PLAYER_SNEAK					= register(new TypePlayerSneak("PLAYER_SNEAK"));
	public final TypePlayerTakeDamage				PLAYER_TAKE_DAMAGE				= register(new TypePlayerTakeDamage("PLAYER_TAKE_DAMAGE"));
	public final TypePlayerToggleSneak				PLAYER_TOGGLE_SNEAK				= register(new TypePlayerToggleSneak("PLAYER_TOGGLE_SNEAK"));
	public final TypePlayerVehicleEnter				PLAYER_VEHICLE_ENTER			= register(new TypePlayerVehicleEnter("PLAYER_VEHICLE_ENTER"));
	public final TypePlayerVehicleLeave				PLAYER_VEHICLE_LEAVE			= register(new TypePlayerVehicleLeave("PLAYER_VEHICLE_LEAVE"));

	// ----- server
	public final TypeServerAchievementAward			SERVER_ACHIEVEMENT_AWARD		= Version.ATLEAST_1_15 ? null : register(new TypeServerAchievementAward("SERVER_ACHIEVEMENT_AWARD"));
	public final TypeServerActions					SERVER_ACTIONS					= register(new TypeServerActions("SERVER_ACTIONS"));
	public final TypeServerCameraModeToggle			SERVER_CAMERA_MODE_TOGGLE		= register(new TypeServerCameraModeToggle("SERVER_CAMERA_MODE_TOGGLE"));
	public final TypeServerCommandsPerform			SERVER_COMMANDS_PERFORM			= register(new TypeServerCommandsPerform("SERVER_COMMANDS_PERFORM"));

	// ----- server : entities
	public final TypeServerEntitiesDamage			SERVER_ENTITIES_DAMAGE			= register(new TypeServerEntitiesDamage("SERVER_ENTITIES_DAMAGE"));
	public final TypeServerEntitiesKill				SERVER_ENTITIES_KILL			= register(new TypeServerEntitiesKill("SERVER_ENTITIES_KILL"));
	public final TypeServerEntitiesKillLinked		SERVER_ENTITIES_KILL_LINKED		= register(new TypeServerEntitiesKillLinked("SERVER_ENTITIES_KILL_LINKED"));
	public final TypeServerEntitiesSpawn			SERVER_ENTITIES_SPAWN			= register(new TypeServerEntitiesSpawn("SERVER_ENTITIES_SPAWN"));
	public final TypeServerEntitiesTeleport			SERVER_ENTITIES_TELEPORT		= register(new TypeServerEntitiesTeleport("SERVER_ENTITIES_TELEPORT"));

	// ----- server : items
	public final TypeServerItemsClear				SERVER_ITEMS_CLEAR				= register(new TypeServerItemsClear("SERVER_ITEMS_CLEAR"));
	public final TypeServerItemsDrop				SERVER_ITEMS_DROP				= register(new TypeServerItemsDrop("SERVER_ITEMS_DROP"));
	public final TypeServerItemsGive				SERVER_ITEMS_GIVE				= register(new TypeServerItemsGive("SERVER_ITEMS_GIVE"));
	public final TypeServerItemsModify				SERVER_ITEMS_MODIFY				= register(new TypeServerItemsModify("SERVER_ITEMS_MODIFY"));
	public final TypeServerItemsTake				SERVER_ITEMS_TAKE				= register(new TypeServerItemsTake("SERVER_ITEMS_TAKE"));

	// ----- server : physical
	public final TypeServerBlocksPlace				SERVER_BLOCKS_PLACE				= register(new TypeServerBlocksPlace("SERVER_BLOCKS_PLACE"));
	public final TypeServerExplosionsCreate			SERVER_EXPLOSIONS_CREATE		= register(new TypeServerExplosionsCreate("SERVER_EXPLOSIONS_CREATE"));
	public final TypeServerFireworksLaunch			SERVER_FIREWORKS_LAUNCH			= register(new TypeServerFireworksLaunch("SERVER_FIREWORKS_LAUNCH"));
	public final TypeServerLightningStrike			SERVER_LIGHTNING_STRIKE			= register(new TypeServerLightningStrike("SERVER_LIGHTNING_STRIKE"));
	public final TypeServerPlayerDamage				SERVER_PLAYER_DAMAGE			= register(new TypeServerPlayerDamage("SERVER_PLAYER_DAMAGE"));
	public final TypeServerPlayerEffectsGive		SERVER_PLAYER_EFFECTS_GIVE		= register(new TypeServerPlayerEffectsGive("SERVER_PLAYER_EFFECTS_GIVE"));
	public final TypeServerPlayerEffectsRemove		SERVER_PLAYER_EFFECTS_REMOVE	= register(new TypeServerPlayerEffectsRemove("SERVER_PLAYER_EFFECTS_REMOVE"));
	public final TypeServerPlayerTeleport			SERVER_PLAYER_TELEPORT			= register(new TypeServerPlayerTeleport("SERVER_PLAYER_TELEPORT"));

	// ----- server : logic
	public final TypeServerLogicMoney				SERVER_LOGIC_MONEY				= register(new TypeServerLogicMoney("SERVER_LOGIC_MONEY"));
	public final TypeServerLogicPoints				SERVER_LOGIC_POINTS				= register(new TypeServerLogicPoints("SERVER_LOGIC_POINTS"));
	public final TypeServerLogicVariable			SERVER_LOGIC_VARIABLE			= register(new TypeServerLogicVariable("SERVER_LOGIC_VARIABLE"));
	public final TypeServerLogicModelVariable		SERVER_LOGIC_MODEL_VARIABLE		= register(new TypeServerLogicModelVariable("SERVER_LOGIC_MODEL_VARIABLE"));
	public final TypeServerLogicServerVariable		SERVER_LOGIC_SERVER_VARIABLE	= register(new TypeServerLogicServerVariable("SERVER_LOGIC_SERVER_VARIABLE"));
	public final TypeServerLogicXP					SERVER_LOGIC_XP					= register(new TypeServerLogicXP("SERVER_LOGIC_XP"));

	// ----- values
	public static QuestObjectTypes inst() {
		return QuestCreator.inst().getQuestObjectTypes();
	}

	@Override
	public QuestObjectType defaultValue() {
		return NONE;
	}

}
