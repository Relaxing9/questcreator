package com.guillaumevdn.questcreator.lib.scoreboard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import com.guillaumevdn.gcore.lib.chat.PlayerChatEvent;
import com.guillaumevdn.gcore.lib.scoreboard.Scoreboard;
import com.guillaumevdn.gcore.lib.scoreboard.ScoreboardBuilder;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.quest.DetailedProgressionMode;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsText;

/**
 * @author GuillaumeVDN
 */
public final class ScoreboardManagerMultipleQuestsScrollable extends ScoreboardManager {

	private Map<UUID, Integer> startPositions = new HashMap<>();
	private Map<UUID, Integer> maxPositions = new HashMap<>();
	private Map<Player, List<String>> lineCache = new WeakHashMap<>();
	private Set<Player> selecting = new HashSet<>();
	private Set<Player> mustTakeCache = new HashSet<>();

	public ScoreboardManagerMultipleQuestsScrollable() {
		super(ScoreboardMode.MULTIPLE_QUESTS_SCROLLABLE);
	}

	@Override
	public Consumer<ScoreboardBuilder> buildUpdater(Player player) {
		return builder -> {
			// title
			builder.title(TextQC.textScoreboardMultipleQuestTitle.replace(player).parseLine());
			// content
			List<String> cache = !mustTakeCache.remove(player) ? null : lineCache.get(player); // maybe take cached lines because we come from a method to just
																								// adapt height
			List<String> lines = cache;
			if (lines == null) {
				List<Quest> quests = UserQC.forCached(player, user -> user.getDisplaySortedCachedActiveQuestsForScoreboard(player), null);
				List<String> questsText = new ArrayList<>();
				if (quests != null && !quests.isEmpty()) {
					quests.forEach(quest -> questsText.addAll(TextQC.textScoreboardMultipleQuestContentQuest.replace(quest)
							.replace("{detailed_progression}", () -> QuestUtilsText.buildBranchesProgression(DetailedProgressionMode.SCOREBOARD, false, quest))
							.parseLines()));
					lines = TextQC.textScoreboardMultipleQuestContent.replace(player).replace("{quests}", () -> questsText).parseLines();
				}
				// no content
				else {
					lines = TextQC.textScoreboardMultipleQuestContentNone.replace(player).parseLines();
				}
			}
			// compute positions
			int startPosition = startPositions.computeIfAbsent(player.getUniqueId(), __ -> 0);
			int maxPosition = lines.size() - 16;
			if (maxPosition < 0) {
				maxPosition = 0; // less lines than 16
			}
			maxPositions.put(player.getUniqueId(), maxPosition);
			if (startPosition > maxPosition) {
				startPosition = maxPosition;
				// actually don't force update start position ; it'll just be adapted dynamically ; the player can scroll down when he
				// wants ; startPositions.put(player.getUniqueId(), startPosition);
			}
			// build lines
			builder.addAll(lines.stream().skip(startPosition).limit(16).collect(Collectors.toList()));
			lineCache.put(player, lines);
		};
	}

	public void updateDisplay(Player player) {
		Scoreboard scoreboard = getScoreboard(player);
		if (scoreboard != null) {
			mustTakeCache.add(player);
			scoreboard.update();
		}
	}

	@Override
	public void stop(Player player) {
		super.stop(player);
		lineCache.remove(player);
		mustTakeCache.remove(player);
		selecting.remove(player);
		// - keep positions in memory
	}

	// ----- events
	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void event(PlayerChatEvent event) {
		if (!event.match(ConfigQC.scoreboardScrollChat, false)) {
			return;
		}
		event.setCancelled(true);
		Player player = event.getPlayer();
		if (selecting.add(player)) {
			TextQC.messageScoreboardScrollingStart.send(player);
		} else if (selecting.remove(player)) {
			TextQC.messageScoreboardScrollingStop.send(player);
		}
	}

	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
	public void event(PlayerInteractEvent event) {
		if (event.getAction().equals(Action.PHYSICAL)) {
			return;
		}
		Player player = event.getPlayer();
		if (!selecting.contains(player)) {
			return;
		}
		updateHeight(player, event.getAction().toString().contains("LEFT"));
	}

	private void updateHeight(Player player, boolean goUp) {
		// no scoreboard
		if (getScoreboard(player) == null) {
			selecting.remove(player);
			return;
		}
		// not yet calculated
		Integer current = startPositions.get(player.getUniqueId());
		Integer max = maxPositions.get(player.getUniqueId());
		if (current == null || max == null) {
			return;
		}
		if (current > max) {
			current = max; // force max so it doesn't do nothing when he scrolls down
		}
		// select position
		if (goUp) {
			if (--current < 0) {
				TextQC.messageScoreboardScrollingReachedTop.send(player);
				return;
			}
		} else {
			if (++current > max) {
				TextQC.messageScoreboardScrollingReachedBottom.send(player);
				return;
			}
		}
		// update
		startPositions.put(player.getUniqueId(), current);
		updateDisplay(player);
	}

}
