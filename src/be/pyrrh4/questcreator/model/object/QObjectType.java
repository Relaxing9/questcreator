package be.pyrrh4.questcreator.model.object;

import java.lang.reflect.Constructor;
import java.util.List;

import be.pyrrh4.pyrcore.lib.configuration.YMLConfiguration;
import be.pyrrh4.pyrcore.lib.loadable.Creatable;
import be.pyrrh4.pyrcore.lib.loadable.LoadResult;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingStringList;
import be.pyrrh4.pyrcore.lib.util.ServerVersion;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.model.object.type.ObjectConditions;
import be.pyrrh4.questcreator.model.object.type.ObjectDiverge;
import be.pyrrh4.questcreator.model.object.type.ObjectGroup;
import be.pyrrh4.questcreator.model.object.type.ObjectNoAction;
import be.pyrrh4.questcreator.model.object.type.ObjectRandom;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerAchievementAward;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerBedEnter;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerBedLeave;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerBlockBreak;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerBlockFire;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerBlockInteract;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerBlockPlace;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerBucketFill;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerButtonClick;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerChat;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerChatVariable;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerContainerManipulate;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerDie;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerElytraLand;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerFallDistance;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerFish;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerFrostWalker;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerHealthGain;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerItemConsume;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerItemCraft;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerItemDrop;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerItemEnchant;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerItemFurnaceExtract;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerItemPickup;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerJump;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerJumpHorse;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerLeverClick;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerMobDismount;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerMobKill;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerMobMount;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerMobShear;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerMobSpawnEgg;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerMobTame;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerPlayerKill;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerPortalEnter;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerPortalExit;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerPotionThrow;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerPressurePlateEnable;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerProjectileShoot;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerSneak;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerSneakToggle;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerSprintDistance;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerTreeGrow;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerVehicleDistance;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerVehicleEnter;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerVehicleExit;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerWait;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerWalk;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerWalkDistance;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerXpBottleThrow;
import be.pyrrh4.questcreator.model.object.type.player.ObjectPlayerXpGain;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerAchievementGive;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerActionList;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerActionbarSend;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerBlockPlace;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerCameraModeToggle;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerCheckpointCreate;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerCheckpointRestart;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerCommandsPerform;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerExplosionCreate;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerFireworkSpawn;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerItemsDrop;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerItemsGive;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerItemsRemove;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerJournalEntryAdd;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerJournalEntryRemove;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerLightningStrike;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerMobKill;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerMobSpawn;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerMobTeleport;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerMoneyChange;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerParticlesDisplay;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerPlayerClear;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerPlayerDamage;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerPlayerEffectsGive;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerPlayerEffectsRemove;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerPlayerTeleport;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerTabChange;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerTitleSend;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerVariableChange;
import be.pyrrh4.questcreator.model.object.type.server.ObjectServerXpChange;


public final class QObjectType implements Creatable<QObject>, Comparable<QObjectType> {

	// special
	public static final QObjectType CONDITIONS = registerType("CONDITIONS", ObjectConditions.class, Category.SPECIAL);
	public static final QObjectType DIVERGE = registerType("DIVERGE", ObjectDiverge.class, Category.SPECIAL);
	public static final QObjectType GROUP = registerType("GROUP", ObjectGroup.class, Category.SPECIAL);
	public static final QObjectType NO_ACTION = registerType("NO_ACTION", ObjectNoAction.class, Category.SPECIAL);
	public static final QObjectType RANDOM = registerType("RANDOM", ObjectRandom.class, Category.SPECIAL);

	// player
	public static final QObjectType PLAYER_ACHIEVEMENT_AWARD = registerType("PLAYER_ACHIEVEMENT_AWARD", ObjectPlayerAchievementAward.class, Category.PLAYER);
	public static final QObjectType PLAYER_BED_ENTER = registerType("PLAYER_BED_ENTER", ObjectPlayerBedEnter.class, Category.PLAYER);
	public static final QObjectType PLAYER_BED_LEAVE = registerType("PLAYER_BED_LEAVE", ObjectPlayerBedLeave.class, Category.PLAYER);
	public static final QObjectType PLAYER_BLOCK_BREAK = registerType("PLAYER_BLOCK_BREAK", ObjectPlayerBlockBreak.class, Category.PLAYER);
	public static final QObjectType PLAYER_BLOCK_FIRE = registerType("PLAYER_BLOCK_FIRE", ObjectPlayerBlockFire.class, Category.PLAYER);
	public static final QObjectType PLAYER_BLOCK_INTERACT = registerType("PLAYER_BLOCK_INTERACT", ObjectPlayerBlockInteract.class, Category.PLAYER);
	public static final QObjectType PLAYER_BLOCK_PLACE = registerType("PLAYER_BLOCK_PLACE", ObjectPlayerBlockPlace.class, Category.PLAYER);
	public static final QObjectType PLAYER_BUCKET_FILL = registerType("PLAYER_BUCKET_FILL", ObjectPlayerBucketFill.class, Category.PLAYER);
	public static final QObjectType PLAYER_BUTTON_CLICK = registerType("PLAYER_BUTTON_CLICK", ObjectPlayerButtonClick.class, Category.PLAYER);
	public static final QObjectType PLAYER_CHAT = registerType("PLAYER_CHAT", ObjectPlayerChat.class, Category.PLAYER);
	public static final QObjectType PLAYER_CHAT_VARIABLE = registerType("PLAYER_CHAT_VARIABLE", ObjectPlayerChatVariable.class, Category.PLAYER);
	public static final QObjectType PLAYER_CONTAINER_MANIPULATE = registerType("PLAYER_CONTAINER_MANIPULATE", ObjectPlayerContainerManipulate.class, Category.PLAYER);
	public static final QObjectType PLAYER_DIE = registerType("PLAYER_DIE", ObjectPlayerDie.class, Category.PLAYER);
	public static final QObjectType PLAYER_ELYTRA_LAND = registerType("PLAYER_ELYTRA_LAND", ObjectPlayerElytraLand.class, Category.PLAYER, ServerVersion.MC_1_9);
	public static final QObjectType PLAYER_FALL_DISTANCE = registerType("PLAYER_FALL_DISTANCE", ObjectPlayerFallDistance.class, Category.PLAYER);
	public static final QObjectType PLAYER_FISH = registerType("PLAYER_FISH", ObjectPlayerFish.class, Category.PLAYER);
	public static final QObjectType PLAYER_FROST_WALKER = registerType("PLAYER_FROST_WALKER", ObjectPlayerFrostWalker.class, Category.PLAYER, ServerVersion.MC_1_9);
	public static final QObjectType PLAYER_HEALTH_GAIN = registerType("PLAYER_HEALTH_GAIN", ObjectPlayerHealthGain.class, Category.PLAYER);
	public static final QObjectType PLAYER_ITEM_CONSUME = registerType("PLAYER_ITEM_CONSUME", ObjectPlayerItemConsume.class, Category.PLAYER);
	public static final QObjectType PLAYER_ITEM_CRAFT = registerType("PLAYER_ITEM_CRAFT", ObjectPlayerItemCraft.class, Category.PLAYER);
	public static final QObjectType PLAYER_ITEM_DROP = registerType("PLAYER_ITEM_DROP", ObjectPlayerItemDrop.class, Category.PLAYER);
	public static final QObjectType PLAYER_ITEM_ENCHANT = registerType("PLAYER_ITEM_ENCHANT", ObjectPlayerItemEnchant.class, Category.PLAYER);
	public static final QObjectType PLAYER_ITEM_FURNACE_EXTRACT = registerType("PLAYER_ITEM_FURNACE_EXTRACT", ObjectPlayerItemFurnaceExtract.class, Category.PLAYER);
	public static final QObjectType PLAYER_ITEM_PICKUP = registerType("PLAYER_ITEM_PICKUP", ObjectPlayerItemPickup.class, Category.PLAYER);
	public static final QObjectType PLAYER_JUMP = registerType("PLAYER_JUMP", ObjectPlayerJump.class, Category.PLAYER);
	public static final QObjectType PLAYER_JUMP_HORSE = registerType("PLAYER_JUMP_HORSE", ObjectPlayerJumpHorse.class, Category.PLAYER, ServerVersion.MC_1_9);
	public static final QObjectType PLAYER_LEVER_CLICK = registerType("PLAYER_LEVER_CLICK", ObjectPlayerLeverClick.class, Category.PLAYER);
	public static final QObjectType PLAYER_MOB_DISMOUNT = registerType("PLAYER_MOB_DISMOUNT", ObjectPlayerMobDismount.class, Category.PLAYER);
	public static final QObjectType PLAYER_MOB_KILL = registerType("PLAYER_MOB_KILL", ObjectPlayerMobKill.class, Category.PLAYER);
	public static final QObjectType PLAYER_MOB_MOUNT = registerType("PLAYER_MOB_MOUNT", ObjectPlayerMobMount.class, Category.PLAYER);
	public static final QObjectType PLAYER_MOB_SHEAR = registerType("PLAYER_MOB_SHEAR", ObjectPlayerMobShear.class, Category.PLAYER);
	public static final QObjectType PLAYER_MOB_SPAWN_EGG = registerType("PLAYER_MOB_SPAWN_EGG", ObjectPlayerMobSpawnEgg.class, Category.PLAYER);
	public static final QObjectType PLAYER_MOB_TAME = registerType("PLAYER_MOB_TAME", ObjectPlayerMobTame.class, Category.PLAYER);
	public static final QObjectType PLAYER_PLAYER_KILL = registerType("PLAYER_PLAYER_KILL", ObjectPlayerPlayerKill.class, Category.PLAYER);
	public static final QObjectType PLAYER_PORTAL_ENTER = registerType("PLAYER_PORTAL_ENTER", ObjectPlayerPortalEnter.class, Category.PLAYER);
	public static final QObjectType PLAYER_PORTAL_EXIT = registerType("PLAYER_PORTAL_EXIT", ObjectPlayerPortalExit.class, Category.PLAYER);
	public static final QObjectType PLAYER_POTION_THROW = registerType("PLAYER_POTION_THROW", ObjectPlayerPotionThrow.class, Category.PLAYER);
	public static final QObjectType PLAYER_PRESSURE_PLATE_ENABLE = registerType("PLAYER_PRESSURE_PLATE_ENABLE", ObjectPlayerPressurePlateEnable.class, Category.PLAYER);
	public static final QObjectType PLAYER_PROJECTILE_SHOOT = registerType("PLAYER_PROJECTILE_SHOOT", ObjectPlayerProjectileShoot.class, Category.PLAYER);
	public static final QObjectType PLAYER_SNEAK = registerType("PLAYER_SNEAK", ObjectPlayerSneak.class, Category.PLAYER);
	public static final QObjectType PLAYER_SNEAK_TOGGLE = registerType("PLAYER_SNEAK_TOGGLE", ObjectPlayerSneakToggle.class, Category.PLAYER);
	public static final QObjectType PLAYER_SPRINT_DISTANCE = registerType("PLAYER_SPRINT_DISTANCE", ObjectPlayerSprintDistance.class, Category.PLAYER);
	public static final QObjectType PLAYER_TREE_GROW = registerType("PLAYER_TREE_GROW", ObjectPlayerTreeGrow.class, Category.PLAYER);
	public static final QObjectType PLAYER_VEHICLE_DISTANCE = registerType("PLAYER_VEHICLE_DISTANCE", ObjectPlayerVehicleDistance.class, Category.PLAYER);
	public static final QObjectType PLAYER_VEHICLE_ENTER = registerType("PLAYER_VEHICLE_ENTER", ObjectPlayerVehicleEnter.class, Category.PLAYER);
	public static final QObjectType PLAYER_VEHICLE_EXIT = registerType("PLAYER_VEHICLE_EXIT", ObjectPlayerVehicleExit.class, Category.PLAYER);
	public static final QObjectType PLAYER_WAIT = registerType("PLAYER_WAIT", ObjectPlayerWait.class, Category.PLAYER);
	public static final QObjectType PLAYER_WALK = registerType("PLAYER_WALK", ObjectPlayerWalk.class, Category.PLAYER);
	public static final QObjectType PLAYER_WALK_DISTANCE = registerType("PLAYER_WALK_DISTANCE", ObjectPlayerWalkDistance.class, Category.PLAYER);
	public static final QObjectType PLAYER_XP_BOTTLE_THROW = registerType("PLAYER_XP_BOTTLE_THROW", ObjectPlayerXpBottleThrow.class, Category.PLAYER);
	public static final QObjectType PLAYER_XP_GAIN = registerType("PLAYER_XP_GAIN", ObjectPlayerXpGain.class, Category.PLAYER);

	// server
	public static final QObjectType SERVER_ACHIEVEMENT_GIVE = registerType("SERVER_ACHIEVEMENT_GIVE", ObjectServerAchievementGive.class, Category.SERVER);
	public static final QObjectType SERVER_ACTIONBAR_SEND = registerType("SERVER_ACTIONBAR_SEND", ObjectServerActionbarSend.class, Category.SERVER);
	public static final QObjectType SERVER_ACTION_LIST = registerType("SERVER_ACTION_LIST", ObjectServerActionList.class, Category.SERVER);
	public static final QObjectType SERVER_BLOCK_PLACE = registerType("SERVER_BLOCK_PLACE", ObjectServerBlockPlace.class, Category.SERVER);
	public static final QObjectType SERVER_CAMERA_MODE_TOGGLE = registerType("SERVER_CAMERA_MODE_TOGGLE", ObjectServerCameraModeToggle.class, Category.SERVER);
	public static final QObjectType SERVER_CHECKPOINT_CREATE = registerType("SERVER_CHECKPOINT_CREATE", ObjectServerCheckpointCreate.class, Category.SERVER);
	public static final QObjectType SERVER_CHECKPOINT_RESTART = registerType("SERVER_CHECKPOINT_RESTART", ObjectServerCheckpointRestart.class, Category.SERVER);
	public static final QObjectType SERVER_COMMANDS_PERFORM = registerType("SERVER_COMMANDS_PERFORM", ObjectServerCommandsPerform.class, Category.SERVER);
	public static final QObjectType SERVER_EXPLOSION_CREATE = registerType("SERVER_EXPLOSION_CREATE", ObjectServerExplosionCreate.class, Category.SERVER);
	public static final QObjectType SERVER_FIREWORK_SPAWN = registerType("SERVER_FIREWORK_SPAWN", ObjectServerFireworkSpawn.class, Category.SERVER);
	public static final QObjectType SERVER_ITEMS_DROP = registerType("SERVER_ITEMS_DROP", ObjectServerItemsDrop.class, Category.SERVER);
	public static final QObjectType SERVER_ITEMS_GIVE = registerType("SERVER_ITEMS_GIVE", ObjectServerItemsGive.class, Category.SERVER);
	public static final QObjectType SERVER_ITEMS_REMOVE = registerType("SERVER_ITEMS_REMOVE", ObjectServerItemsRemove.class, Category.SERVER);
	public static final QObjectType SERVER_JOURNAL_ENTRY_ADD = registerType("SERVER_JOURNAL_ENTRY_ADD", ObjectServerJournalEntryAdd.class, Category.SERVER);
	public static final QObjectType SERVER_JOURNAL_ENTRY_REMOVE = registerType("SERVER_JOURNAL_ENTRY_REMOVE", ObjectServerJournalEntryRemove.class, Category.SERVER);
	public static final QObjectType SERVER_LIGHTNING_STRIKE = registerType("SERVER_LIGHTNING_STRIKE", ObjectServerLightningStrike.class, Category.SERVER);
	public static final QObjectType SERVER_MOB_KILL = registerType("SERVER_MOB_KILL", ObjectServerMobKill.class, Category.SERVER);
	public static final QObjectType SERVER_MOB_SPAWN = registerType("SERVER_MOB_SPAWN", ObjectServerMobSpawn.class, Category.SERVER);
	public static final QObjectType SERVER_MOB_TELEPORT = registerType("SERVER_MOB_TELEPORT", ObjectServerMobTeleport.class, Category.SERVER);
	public static final QObjectType SERVER_MONEY_CHANGE = registerType("SERVER_MONEY_CHANGE", ObjectServerMoneyChange.class, Category.SERVER);
	public static final QObjectType SERVER_PARTICLES_DISPLAY = registerType("SERVER_PARTICLES_DISPLAY", ObjectServerParticlesDisplay.class, Category.SERVER);
	public static final QObjectType SERVER_PLAYER_CLEAR = registerType("SERVER_PLAYER_CLEAR", ObjectServerPlayerClear.class, Category.SERVER);
	public static final QObjectType SERVER_PLAYER_DAMAGE = registerType("SERVER_PLAYER_DAMAGE", ObjectServerPlayerDamage.class, Category.SERVER);
	public static final QObjectType SERVER_PLAYER_EFFECTS_GIVE = registerType("SERVER_PLAYER_EFFECTS_GIVE", ObjectServerPlayerEffectsGive.class, Category.SERVER);
	public static final QObjectType SERVER_PLAYER_EFFECTS_REMOVE = registerType("SERVER_PLAYER_EFFECTS_REMOVE", ObjectServerPlayerEffectsRemove.class, Category.SERVER);
	public static final QObjectType SERVER_PLAYER_TELEPORT = registerType("SERVER_PLAYER_TELEPORT", ObjectServerPlayerTeleport.class, Category.SERVER);
	public static final QObjectType SERVER_TAB_CHANGE = registerType("SERVER_TAB_CHANGE", ObjectServerTabChange.class, Category.SERVER);
	public static final QObjectType SERVER_TITLE_SEND = registerType("SERVER_TITLE_SEND", ObjectServerTitleSend.class, Category.SERVER);
	public static final QObjectType SERVER_VARIABLE_CHANGE = registerType("SERVER_VARIABLE_CHANGE", ObjectServerVariableChange.class, Category.SERVER);
	public static final QObjectType SERVER_XP_CHANGE = registerType("SERVER_XP_CHANGE", ObjectServerXpChange.class, Category.SERVER);

	// registration
	public static QObjectType registerType(String id, Class<? extends QObject> objectClass, Category category) {
		return registerType(id, objectClass, category, ServerVersion.UNSUPPORTED, ServerVersion.MC_1_13_2);
	}

	public static QObjectType registerType(String id, Class<? extends QObject> objectClass, Category category, String... requiredPlugins) {
		return registerType(id, objectClass, category, ServerVersion.UNSUPPORTED, ServerVersion.MC_1_13_2, requiredPlugins);
	}

	public static QObjectType registerType(String id, Class<? extends QObject> objectClass, Category category, ServerVersion minVersion, String... requiredPlugins) {
		return registerType(id, objectClass, category, minVersion, ServerVersion.MC_1_13_2, requiredPlugins);
	}

	public static QObjectType registerType(String id, Class<? extends QObject> objectClass, Category category, ServerVersion minVersion, ServerVersion maxVersion, String... requiredPlugins) {
		id = id.toUpperCase();
		QObjectType type = new QObjectType(id, objectClass, category, minVersion, maxVersion, requiredPlugins);
		QuestCreator.inst().getModelManager().getQuestObjectTypes().put(id, type);
		return type;
	}

	public static QObjectType valueOf(String id) {
		return QuestCreator.inst().getModelManager().getQuestObjectTypes().get(id.toUpperCase());
	}

	public static List<QObjectType> values() {
		return Utils.asList(QuestCreator.inst().getModelManager().getQuestObjectTypes().values());
	}

	// base
	private String id;
	private Class<? extends QObject> objectClass;
	private Category category;
	private ServerVersion minVersion, maxVersion;
	private List<String> requiredPlugins;

	private QObjectType(String id, Class<? extends QObject> objectClass, Category category, ServerVersion minVersion, ServerVersion maxVersion, String... requiredPlugins) {
		this.id = id;
		this.objectClass = objectClass;
		this.category = category;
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
		return category.equals(Category.PLAYER) || equals(DIVERGE);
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
		QuestCreator.inst().getModelManager().getQuestObjectTypes().remove(id.toUpperCase());
		return null;
	}

	@Override
	public LoadResult<QObject> createNew(Loadable<?> parent, String id) {
		return createNew(parent, id, null, null, null);
	}

	@Override
	public LoadResult<QObject> createNew(Loadable<?> parent, String id, YMLConfiguration config, String configPath, String configErrorPrefix) {
		// invalid version
		if (ServerVersion.CURRENT.isLessThan(this.getMinVersion())) {
			return new LoadResult<QObject>(parent.loadResult().getConfigErrorPrefix(), new ObjectNoAction(parent, id), "object type '" + this.getId() + "' requires at least server version " + this.getMinVersion().getName() + " (this server is running " + ServerVersion.CURRENT.getName() + ")", true);
		}
		if (ServerVersion.CURRENT.isGreaterThan(this.getMaxVersion())) {
			return new LoadResult<QObject>(parent.loadResult().getConfigErrorPrefix(), new ObjectNoAction(parent, id), "object type '" + this.getId() + "' supports maximum server version " + this.getMaxVersion().getName() + " (this server is running " + ServerVersion.CURRENT.getName() + ")", true);
		}

		// invalid plugins
		for (String requiredPlugin : this.getRequiredPlugins()) {
			if (!Utils.isPluginEnabled(requiredPlugin)) {
				return new LoadResult<QObject>(parent.loadResult().getConfigErrorPrefix(), new ObjectNoAction(parent, id), "object type '" + this.getId() + "' requires plugin " + requiredPlugin + " to be fully enabled", true);
			}
		}

		// initialize object
		try {
			// create instance
			Constructor<? extends QObject> constructor = this.getObjectClass().getConstructor(Loadable.class, String.class);
			QObject object = constructor.newInstance(parent, id);
			// load settings from config
			object.loadResult().setConfigErrorPrefix(configErrorPrefix);
			if (config != null && configPath != null) {
				object.loadSettings(config, configPath);
			}
			// it's a group and it calls itself
			if (object instanceof ObjectGroup) {
				ObjectGroup objectGroup = (ObjectGroup) object;
				List<String> value = objectGroup.getSetting("group_objects", SettingStringList.class).getValue();
				if (value != null && value.contains(id)) {
					object.loadResult().setError("a group can't contain itself");
				}
			}
			// return
			return object.loadResult();
		}
		// couldn't initialize
		catch (Throwable exception) {
			exception.printStackTrace();
			return new LoadResult<QObject>(parent.loadResult().getConfigErrorPrefix(), new ObjectNoAction(parent, id), "an unknown error occured while trying to instanciate object " + this.getObjectClass().getSimpleName(), true);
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
