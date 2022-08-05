package com.guillaumevdn.questcreator.lib.scoreboard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

import com.guillaumevdn.gcore.lib.concurrency.RWWeakHashMap;
import com.guillaumevdn.gcore.lib.integration.Integration;
import com.guillaumevdn.gcore.lib.scoreboard.Scoreboard;
import com.guillaumevdn.gcore.lib.scoreboard.ScoreboardBuilder;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.integration.featherboard.IntegrationInstanceFeatherBoard;
import com.guillaumevdn.questcreator.lib.quest.Quest;

/**
 * @author GuillaumeVDN
 */
public abstract class ScoreboardManager implements Listener {

	private final ScoreboardMode mode;
	private Map<UUID, Scoreboard> scoreboards = new HashMap<>();
	private RWWeakHashMap<Player, Boolean> stoppedNoContent = new RWWeakHashMap<>(10, 1f);

	public ScoreboardManager(ScoreboardMode mode) {
		this.mode = mode;
	}

	// ----- get
	public final ScoreboardMode getMode() {
		return mode;
	}

	public Scoreboard getScoreboard(Player player) {
		return scoreboards.get(player.getUniqueId());
	}

	// ----- do
	public void enable() {
		Bukkit.getPluginManager().registerEvents(this, QuestCreator.inst());
		if (ConfigQC.stopScoreboardIfNoContent) {
			QuestCreator.inst().registerTask("scoreboard_content_restart", true, 10, () -> {
				for (Player player : stoppedNoContent.copyKeys()) {
					start(player);
				}
			});
		}
	}

	public void disable() {
		HandlerList.unregisterAll(this);
		Integration<IntegrationInstanceFeatherBoard> featherBoard = QuestCreator.inst().getIntegration("FeatherBoard");
		scoreboards.values().forEach(scoreboard -> {
			scoreboard.stop();
			if (featherBoard.isActivated()) {
				featherBoard.getInstance().restoreFB(scoreboard.getPlayer());
			}
		});
		scoreboards.clear();
	}

	public void start(Player player) {
		// stop previous if has
		Scoreboard scoreboard = scoreboards.remove(player.getUniqueId());
		if (scoreboard != null) {
			scoreboard.stop();
		}

		// no content ; don't start
		if (ConfigQC.stopScoreboardIfNoContent && !hasContent(player)) {
			stoppedNoContent.put(player, true);
			return;
		}

		QuestCreator.inst().operateSync(() -> {
			// disable FeatherBoard
			Integration<IntegrationInstanceFeatherBoard> featherBoard = QuestCreator.inst().getIntegration("FeatherBoard");
			if (featherBoard.isActivated()) {
				featherBoard.getInstance().disableFB(player);
			}

			// start scorebard
			UserQC.forCached(player, user -> {
				if (user.isScoreboardToggle()) {
					Scoreboard scb = new Scoreboard(QuestCreator.inst(), player, buildUpdater(player), !ConfigQC.stopScoreboardIfNoContent ? null : () -> {
						if (!hasContent(player)) {
							stoppedNoContent.put(player, true);
							stop(player);
							return false;
						}
						return true;
					}, ConfigQC.scoreboardUpdateTicks);
					scb.start();
					scoreboards.put(player.getUniqueId(), scb);
					stoppedNoContent.remove(player);
				} else {
					restoreFB(player);
				}
			});
		});
	}

	private void restoreFB(Player player) {
		Integration<IntegrationInstanceFeatherBoard> featherBoard = QuestCreator.inst().getIntegration("FeatherBoard");
		if (featherBoard.isActivated()) {
			featherBoard.getInstance().restoreFB(player);
		}
	}

	public void stop(Player player) {
		Scoreboard scoreboard = scoreboards.remove(player.getUniqueId());
		if (scoreboard != null) {
			scoreboard.stop();
			restoreFB(player);
		}
	}

	public void update(Player player) {
		Scoreboard scoreboard = getScoreboard(player);
		if (scoreboard != null) {
			scoreboard.update();
		}
	}

	protected abstract Consumer<ScoreboardBuilder> buildUpdater(Player player);

	public final boolean hasContent(Player player) {
		List<Quest> quests = UserQC.forCached(player, user -> user.getDisplaySortedCachedActiveQuestsForScoreboard(player), null);
		return quests != null && !quests.isEmpty();
	}

}
