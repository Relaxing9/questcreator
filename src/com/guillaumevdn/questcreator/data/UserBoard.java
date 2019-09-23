package com.guillaumevdn.questcreator.data;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.data.DataBoard;
import com.guillaumevdn.gcore.lib.data.DataManager.Callback;
import com.guillaumevdn.gcore.lib.data.mysql.Query;
import com.guillaumevdn.gcore.lib.event.GUserPulledEvent;
import com.guillaumevdn.gcore.lib.event.GUsersPulledOnlineEvent;
import com.guillaumevdn.gcore.lib.util.Handler;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.module.quest.Quest.PauseResult;
import com.guillaumevdn.questcreator.module.quest.QuestAwaiting;

public class UserBoard extends DataBoard<QCUser> implements Listener {

	// misc
	private transient boolean initialized = false;
	private transient boolean mustPullOnlineAfterInitialization = false;

	public boolean isInitialized() {
		return initialized;
	}

	public void setInitialized(boolean initialized) {
		this.initialized = initialized;
	}

	public boolean isMustPullOnlineAfterInitialization() {
		return mustPullOnlineAfterInitialization;
	}

	public void setMustPullOnlineAfterInitialization(boolean mustPullOnlineAfterInitialization) {
		this.mustPullOnlineAfterInitialization = mustPullOnlineAfterInitialization;
	}

	// fields
	private Map<UserInfo, QCUser> cache = new HashMap<UserInfo, QCUser>();

	// get
	public Map<UserInfo, QCUser> getCache() {
		return Collections.unmodifiableMap(cache);
	}

	@Override
	public QCUser getElement(Object param) {
		if (param instanceof OfflinePlayer) {
			return cache.get(new UserInfo((OfflinePlayer) param));
		} else if (param instanceof UUID) {
			return cache.get(new UserInfo((UUID) param));
		} else if (param instanceof UserInfo) {
			return cache.get((UserInfo) param);
		}
		throw new IllegalArgumentException("param type " + param.getClass() + " isn't allowed");
	}

	// methods
	public void pullOnline() {
		// get users
		final List<QCUser> toPull = new ArrayList<>();
		for (Player pl : Utils.getOnlinePlayers()) {
			UserInfo info = new UserInfo(pl);
			QCUser user = cache.get(info);
			if (user == null) cache.put(info, user = new QCUser(info));// add to cache
			toPull.add(user);// add to pull
		}
		// pull users
		pullAsync(toPull, new Callback() {
			@Override
			public void callback() {
				for (QCUser user : toPull) {
					pulledUsed(user, null);
				}
			}
		});
	}

	/**
	 * Loads an user, overwriting the current cached data if any is present - also loads user quests if is an online player
	 * @param info the user info
	 * @param finalCallback final callback (or null)
	 */
	public void loadUser(final UserInfo info, final Callback finalCallback) {
		// get user or add to cache
		final QCUser user;
		if (cache.containsKey(info)) {
			user = cache.get(info);
		} else {
			cache.put(info, user = new QCUser(info));
		}
		// pull user
		user.pullAsync(new Callback() {
			@Override
			public void callback() {
				pulledUsed(user, finalCallback);
			}
		});
	}

	private void pulledUsed(final QCUser user, final Callback finalCallback) {
		// not online
		final Player player = user.getInfo().toPlayer();
		if (player == null) {
			// final callback (early)
			if (finalCallback != null) finalCallback.callback();
			return;
		}
		// notify model loading errors
		if (QCPerm.QUESTCREATOR_COMMAND_EDIT.has(player) || QCPerm.QUESTCREATOR_ADMIN.has(player)) {
			QuestCreator.inst().getModuleManager().notifyLoadingErrors(player);
		}
		// add journal
		if (user.isJournalToggle()) {
			QuestCreator.inst().getJournalUtils().give(player);
		}
		// pull quests
		QuestCreator.inst().pluginLog(null, null, null, null, null, "{USER-LOAD} Player " + player.getName() + " : connected, pulling quests...");
		QuestCreator.inst().getData().getQuests().pullAsync(Utils.asList(user.getInfo()), new Callback() {
			@Override
			public void callback() {
				user.setLoadedQuests(true);
				QuestCreator.inst().pluginLog(null, null, null, null, null, "{USER-LOAD} Player " + player.getName() + " : pulled quests");
				// resync
				new Handler() {
					@Override
					public void execute() {
						keepGoing();
					}
				}.runSync();
			}
			private void keepGoing() {
				// resume quests
				int resumed = QuestCreator.inst().getQuestManager().resumeQuests(player);
				QuestCreator.inst().pluginLog(null, null, null, null, null, "{USER-LOAD} Player " + player.getName() + " : resumed " + resumed + " quest" + Utils.getPlural(resumed) + " ; auto starting...");

				// clean duplicates
				QuestCreator.inst().getData().getQuests().cleanDuplicates();

				// auto start quests
				QuestCreator.inst().getQuestManager().autoStartQuests(player);

				// camera mode settings
				for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(player))) {
					if (quest.isCameraMode()) {
						// update fly settings
						player.setAllowFlight(true);
						player.setFlying(true);
						// show and fly speed
						Utils.hideFromAll(player);
						player.setFlySpeed(0.005F);
						break;
					}
				}

				// scoreboard
				QuestCreator.inst().getQuestManager().updateScoreboard(player);

				// final callback
				if (finalCallback != null) finalCallback.callback();
			}
		});
	}

	/**
	 * Unloads an user from the cache, pause his quests (where leader), and if online : remove the quest journal, reset camera mode, remove scoreboard
	 * <br>Use this with caution, you shouldn't unload an online player. This is called automatically when an user switches profile.
	 * @param info the user info
	 */
	public void unloadUser(UserInfo info) {
		// loaded
		QCUser user = cache.remove(info);
		if (user != null) {
			// pause quests
			List<Quest> toSave = new ArrayList<Quest>(), toDelete = new ArrayList<Quest>();
			for (Quest quest : QuestCreator.inst().getData().getQuests().getElementsLeader(user.getInfo())) {
				PauseResult result = quest.pauseQuest();
				if (result.equals(PauseResult.MUST_DELETE)) {
					toDelete.add(quest);
				} else if (result.equals(PauseResult.MUST_SAVE)) {
					toSave.add(quest);
				}
				QuestCreator.inst().getData().getQuests().clean(quest);
			}
			QuestCreator.inst().getData().getQuests().pushAsync(toSave);
			QuestCreator.inst().getData().getQuests().deleteAsync(toDelete);
			QuestCreator.inst().pluginLog(null, null, null, null, null, "{USER-UNLOAD} Player " + info.toOfflinePlayer().getName() + " : saved quests");

			// not online
			Player player = info.toPlayer();
			if (player == null) {
				return;
			}

			// leave awaiting quests
			QuestAwaiting awaiting = QuestCreator.inst().getQuestManager().getAwaitingQuest(player);
			if (awaiting != null) {
				awaiting.leave(player);
			}

			// remove journal
			QuestCreator.inst().getJournalUtils().remove(player);

			// reset camera mode settings
			for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(user.getInfo())) {
				if (quest.isCameraMode()) {
					// update fly settings
					player.setAllowFlight(false);
					player.setFlying(false);
					// show and speed
					Utils.showToAll(player);
					Utils.resetFlySpeed(player);
					Utils.resetWalkSpeed(player);
					break;
				}
			}

			// remove scoreboard
			if (QuestCreator.inst().getQuestManager().getScoreboards().containsKey(player)) {
				QuestCreator.inst().getQuestManager().getScoreboards().remove(player).deactivate();
			}
			QuestCreator.inst().pluginLog(null, null, null, null, null, "{USER-UNLOAD} Player " + info.toOfflinePlayer().getName() + " : done");
		}
	}

	// events
	private Map<Player, PlayerJoinEvent> lastJoinEvents = new HashMap<>();

	@EventHandler(priority = EventPriority.LOWEST)
	public void event(PlayerJoinEvent event) {
		lastJoinEvents.put(event.getPlayer(), event);
	}

	@EventHandler(priority = EventPriority.LOW)
	public void event(final GUserPulledEvent event) {
		// uninteresting context
		if (!(event.getContext().equals(GUserPulledEvent.Context.JOIN) || event.getContext().equals(GUserPulledEvent.Context.PROFILE_CHANGE))) {
			return;
		}
		// get player
		final Player player = event.getUser().getInfo().toPlayer();
		if (player == null) {
			return;
		}
		// load user
		loadUser(event.getUser().getInfo(), new Callback() {
			@Override
			public void callback() {
				// progress quests because of the join event
				PlayerJoinEvent joinEvent = lastJoinEvents.remove(player);
				if (joinEvent != null) {
					new Handler() {
						@Override
						public void execute() {
							QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(joinEvent, player, null);
						}
					}.runSync();
				}
			}
		});
	}

	@EventHandler(priority = EventPriority.HIGH)
	public void event(PlayerQuitEvent event) {
		// progress quests eventually
		QuestCreator.inst().getQuestManager().progressAttemptPlayerEvent(event, event.getPlayer(), null);
		// unload user
		unloadUser(new UserInfo(event.getPlayer()));
	}

	@EventHandler(priority = EventPriority.LOW)
	public void event(GUsersPulledOnlineEvent event) {
		// wait until board was initialized
		if (!isInitialized()) {
			setMustPullOnlineAfterInitialization(true);
		}
		// otherwise pull online
		else {
			pullOnline();
		}
	}

	// data
	@Override
	public QCDataManager getDataManager() {
		return QuestCreator.inst().getData();
	}

	@Override
	protected final File getJsonFile(QCUser element) {
		return new File(GCore.inst().getUserDataRootFolder() + "/" + element.getDataId() + "/questcreator_user.json");
	}

	@Override
	protected final void jsonPull() {
		throw new UnsupportedOperationException();// can't pull the whole user board
	}

	@Override
	protected final void jsonDelete() {
		File root = GCore.inst().getUserDataRootFolder();
		if (root.exists() && root.isDirectory()) {
			for (File userRoot : root.listFiles()) {
				if (userRoot.exists() && userRoot.isDirectory()) {
					File user = new File(userRoot.getPath() + "/questcreator_user.json");
					if (user.exists()) {
						user.delete();
					}
				}
			}
		}
	}

	// MySQL
	@Override
	protected final String getMySQLTable() {
		return "questcreator_users_v2";
	}

	@Override
	protected final Query getMySQLInitQuery() {
		return new Query(
				// create table if not exists
				"CREATE TABLE IF NOT EXISTS `" + getMySQLTable() + "`("
				+ "id VARCHAR(100) NOT NULL,"
				+ "data LONGTEXT NOT NULL,"
				+ "PRIMARY KEY(id)"
				+ ") ENGINE=InnoDB DEFAULT CHARSET=?;", "utf8");
	}

	@Override
	protected final void mysqlPull() throws SQLException {
		throw new UnsupportedOperationException();// can't pull the whole user board
	}

	@Override
	protected final void mysqlDelete() {
		getDataManager().performMySQLUpdateQuery(new Query("DELETE FROM `" + getMySQLTable() + "`;"));
	}

}
