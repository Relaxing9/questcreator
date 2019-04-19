package com.guillaumevdn.questcreator.quest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GCore;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.messenger.Messenger;
import com.guillaumevdn.gcore.lib.util.Pair;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.api.QuestStartEvent;
import com.guillaumevdn.questcreator.data.PoolData;
import com.guillaumevdn.questcreator.data.PoolDataFrame;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.data.Quest;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.pool.Pool;
import com.guillaumevdn.questcreator.module.pool.timeframe.Period;
import com.guillaumevdn.questcreator.module.pool.timeframe.TimeFrame;

public class QuestAwaiting {

	// base
	private Model model;
	private Player leader;
	private List<Player> coopPlayers = new ArrayList<Player>();
	private StartCause startCause;

	public QuestAwaiting(Model model, Player leader, StartCause startCause) {
		this.model = model;
		this.leader = leader;
		this.startCause = startCause;
	}

	// get
	public Model getModel() {
		return model;
	}

	public Player getLeader() {
		return leader;
	}

	public List<Player> getCoopPlayers() {
		return coopPlayers;
	}

	public List<Player> getPlayers() {
		return Utils.asListMultiple(leader, coopPlayers);
	}

	public StartCause getStartCause() {
		return startCause;
	}

	public int getPlayersCount() {
		return coopPlayers.size() + 1;
	}

	public boolean isPlayer(Player player) {
		return leader.equals(player) || coopPlayers.contains(player);
	}

	public boolean isPlayer(UUID player) {
		if (leader.getUniqueId().equals(player)) {
			return true;
		}
		for (Player pl : coopPlayers) {
			if (pl.getUniqueId().equals(player)) {
				return true;
			}
		}
		return false;
	}

	// methods
	public void message(String message) {
		Messenger.send(getPlayers(), message);
	}

	public void join(Player player) {
		if (player == null) {
			return;
		}
		coopPlayers.add(player);
		String modelName = model.getName(leader);
		Integer modelMin = model.getMinPlayers(leader);
		QCLocale.MSG_QUESTCREATOR_COOPJOIN.send(getPlayers(), "{quest}", modelName, "{player}", player.getName(), "{player_display}", player.getPlayer() == null ? player.getName() : player.getPlayer().getDisplayName());
		if (modelMin != null && getPlayersCount() >= modelMin) QCLocale.MSG_QUESTCREATOR_COOPCANSTART.send(leader, "{quest}", modelName);
	}

	public void leave(Player player) {
		if (player == null) {
			return;
		}

		String modelName = model.getName(leader);
		QCLocale.MSG_QUESTCREATOR_COOPQUIT.send(getPlayers(), "{quest}", modelName, "{player}", player.getName(), "{player_display}", player.getPlayer() == null ? player.getName() : player.getPlayer().getDisplayName());

		// creator
		if (player.equals(leader)) {
			QuestCreator.inst().getQuestManager().getAwaitingQuests().remove(leader);
		}
		// not creator
		else {
			coopPlayers.remove(player);
		}
	}

	public Quest start(boolean recheckStartConditions) {
		// event
		QuestStartEvent event = new QuestStartEvent(model, startCause, leader, coopPlayers);
		Bukkit.getPluginManager().callEvent(event);
		if (event.isCancelled()) {
			return null;
		}
		// check the pool token again, it might have changed
		Pool pool = model.getPool();
		QCUser user = QCUser.get(leader);
		PoolData poolData = null;
		PoolDataFrame poolFrame = null;
		int poolTokens = 0;
		if (pool != null) {
			// not in any time frame period, we can't start
			Pair<TimeFrame, Period> currentTimePeriod = pool.getFirstCurrentPeriod(leader);
			if (currentTimePeriod == null) {
				return null;
			}
			// no data for the current frame period
			poolData = user.getPoolData(pool.getId());
			poolFrame = poolData != null ? poolData.getFrame(currentTimePeriod.getA().getId()) : null;
			if (poolFrame == null || !poolFrame.getLastPeriod().isStartClose(currentTimePeriod.getB())) {
				return null;
			}
			// no tokens remaining
			poolTokens = poolFrame.getTokens(model.getId());
			if (poolTokens <= 0) {
				return null;
			}
		}
		// check the start conditions again, players might have changed things
		List<Player> allPlayers = getPlayers();
		String modelName = model.getName(leader);
		if (recheckStartConditions && !model.areStartConditionsValid(leader, allPlayers, true)) {
			QuestCreator.inst().advancedDebug("Trying to start awaiting quest " + modelName + "(" + model.getId() + ") for player " + leader.getName() + (coopPlayers != null && !coopPlayers.isEmpty() ? " and " + coopPlayers.size() + " coop player" + Utils.getPlural(coopPlayers.size()): "") + " but start conditions aren't complete");
			return null;
		}
		// take a token from the pool data and update
		if (poolFrame != null) {
			poolFrame.setTokens(model.getId(), poolTokens - 1);
			user.updatePoolData(poolData.getPoolId(), poolData);
		}
		// take the start conditions
		model.takeStartConditions(leader, allPlayers);
		// quest
		Quest quest = new Quest(model, new UserInfo(leader), UserInfo.getUsers(coopPlayers));
		// message
		if (!coopPlayers.isEmpty()) QCLocale.MSG_QUESTCREATOR_COOPSTART.send(getPlayers(), "{quest}", modelName);
		// stats
		GCore.inst().getData().getStatistics().add(coopPlayers.isEmpty() ? "questcreator_quests_started" : "questcreator_coop_quests_started_as_leader", leader.getUniqueId(), 1);
		for (Player pl : coopPlayers) GCore.inst().getData().getStatistics().add("questcreator_coop_quests_started", pl.getUniqueId(), 1);
		// start
		quest.start(startCause);
		// unregister this
		QuestCreator.inst().getQuestManager().getAwaitingQuests().remove(leader);
		// log
		if (coopPlayers != null && !coopPlayers.isEmpty()) QuestCreator.inst().advancedDebug("Starting awaiting quest " + model.getId() + " for player " + leader.getName() + " and " + coopPlayers.size() + " coop player" + Utils.getPlural(coopPlayers.size()) + " (" + startCause.toString() + ")");
		return quest;
	}

}
