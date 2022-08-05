package com.guillaumevdn.questcreator.lib.functional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.ReplacerData;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.QuestError;
import com.guillaumevdn.questcreator.lib.quest.QuestState;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUserRole;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStop;

/**
 * @author GuillaumeVDN
 */
public final class FunctionalQuest extends AbstractQuest {

	private final Player player;
	private final List<UUID> cachePlayers;
	private final List<Player> cacheOnlinePlayers;
	private final ElementFunctionalModel model;
	private boolean stopped = false;

	public FunctionalQuest(Player player, ElementFunctionalModel model) {
		super(model.getId());
		this.player = player;
		this.cachePlayers = CollectionUtils.asList(player.getUniqueId());
		this.cacheOnlinePlayers = CollectionUtils.asList(player);
		this.model = model;
	}

	// ----- get
	public ElementFunctionalBranch getModelBranch(String branchId) {
		return getModel().getBranches().getValue(branchId).orNull();
	}

	public ElementFunctionalQuestObject getModelBranchObject(String branchId, String objectId) {
		return getModelBranch(branchId).getObjects().getValue(objectId).orNull();
	}

	// ----- abstract quest
	@Override
	public ElementFunctionalModel getModel() {
		return model;
	}

	@Override
	public void fastFail(QuestStopCause stopCause, String error) {
		QuestUtilsFlowStop.stopQuest(this, false);
		throw new QuestError(stopCause.name() + " : " + error);
	}

	@Override
	public QuestState getState() {
		return stopped ? QuestState.ENDED : QuestState.RUNNING;
	}

	@Override
	public boolean isStopping() {
		return stopped;
	}

	public void setStopped(boolean stopped) {
		this.stopped = stopped;
	}

	@Override
	public void setToSave() {
	}

	@Override
	public void setLastUpdate(long lastUpdate) {
	}

	@Override
	public UUID getLeader() {
		return player.getUniqueId();
	}

	@Override
	public Player getParser() {
		return getOnlineLeader();
	}

	@Override
	public List<UUID> getPlayers(QuestUserRole... roles) {
		if (roles.length == 0 || roles.length > 1 || roles[0].equals(QuestUserRole.LEADER)) {
			return cachePlayers;
		}
		return null;
	}

	@Override
	public List<UUID> getPlayers(Set<QuestUserRole> roles) {
		if (roles.isEmpty() || roles.size() > 1 || roles.contains(QuestUserRole.LEADER)) {
			return cachePlayers;
		}
		return null;
	}

	@Override
	public List<Player> getOnlinePlayers(QuestUserRole... roles) {
		if (roles.length == 0 || roles.length > 1 || roles[0].equals(QuestUserRole.LEADER)) {
			return cacheOnlinePlayers;
		}
		return null;
	}

	@Override
	public List<Player> getOnlinePlayers(Set<QuestUserRole> roles) {
		if (roles.isEmpty() || roles.size() > 1 || roles.contains(QuestUserRole.LEADER)) {
			return cacheOnlinePlayers;
		}
		return null;
	}

	@Override
	public boolean isPlayer(UUID player) {
		return this.player.getUniqueId().equals(player);
	}

	@Override
	public String logspamWorldConfig() {
		return getModel().getWorldRestriction().getWhitelist().parseGeneric().orNull() + "/" + getModel().getWorldRestriction().getBlacklist().parseGeneric().orNull();
	}

	private transient ReplacerData replacerCache = null;

	@Override
	public ReplacerData getReplacerData() {
		return replacerCache != null ? replacerCache : (replacerCache = new ReplacerData()
				.with(player)
				.with("functional quest " + getModelId(), placeholder -> {
					if (placeholder.toLowerCase().startsWith("{variable:")) {
						UserQC leaderUser = UserQC.cachedOrNull(getLeader());
						if (leaderUser != null) {
							return leaderUser.getVariable(placeholder.substring("{variable:".length(), placeholder.length() - 1));
						}
					}
					if (placeholder.toLowerCase().startsWith("{mvariable:")) {
						return getModelVariable(placeholder.substring("{mvariable:".length(), placeholder.length() - 1));
					}
					return null;
				})
				);
	}

}
