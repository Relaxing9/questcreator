package com.guillaumevdn.questcreator.lib.scoreboard;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.scoreboard.ScoreboardBuilder;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.quest.DetailedProgressionMode;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsText;

/**
 * @author GuillaumeVDN
 */
public final class ScoreboardManagerMultipleQuests extends ScoreboardManager {

	public ScoreboardManagerMultipleQuests() {
		super(ScoreboardMode.MULTIPLE_QUESTS);
	}

	@Override
	public Consumer<ScoreboardBuilder> buildUpdater(Player player) {
		return builder -> {
			// title
			builder.title(TextQC.textScoreboardMultipleQuestTitle.replace(player).parseLine());
			// content
			List<Quest> quests = UserQC.forCached(player, user -> user.getDisplaySortedCachedActiveQuestsForScoreboard(player), null);
			List<String> questsText = new ArrayList<>();
			if (quests != null && !quests.isEmpty()) {
				for (Quest quest : quests) {
					questsText.addAll(TextQC.textScoreboardMultipleQuestContentQuest
							.replace(quest)
							.replace(player)
							.replace("{detailed_progression}", () -> QuestUtilsText.buildBranchesProgression(DetailedProgressionMode.SCOREBOARD, false, quest))
							.parseLines());
					if (questsText.size() >= 16) {
						break;
					}
				}
				builder.addAll(TextQC.textScoreboardMultipleQuestContent.replace(player).replace("{quests}", () -> questsText).parseLines());
			} else {
				builder.addAll(TextQC.textScoreboardMultipleQuestContentNone.replace(player).parseLines());
			}
		};
	}

}
