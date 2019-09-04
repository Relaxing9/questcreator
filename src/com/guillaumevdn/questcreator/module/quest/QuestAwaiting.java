package com.guillaumevdn.questcreator.module.quest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.messenger.Messenger;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.StartCause;
import com.guillaumevdn.questcreator.module.model.Model;

public class QuestAwaiting {

	// base
	private Model model;
	private Player leader;
	private List<Player> coopPlayers = new ArrayList<Player>();
	private StartCause startCause;
	private boolean alreadyQueued;

	public QuestAwaiting(Model model, Player leader, StartCause startCause, boolean alreadyQueued) {
		this.model = model;
		this.leader = leader;
		this.startCause = startCause;
		this.alreadyQueued = alreadyQueued;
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
	
	public boolean hasAlreadyQueued() {
		return alreadyQueued;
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

}
