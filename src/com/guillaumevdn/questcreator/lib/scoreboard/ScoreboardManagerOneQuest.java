package com.guillaumevdn.questcreator.lib.scoreboard;

import java.util.function.Consumer;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.ConfigGCore;
import com.guillaumevdn.gcore.lib.scoreboard.ScoreboardBuilder;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.quest.DetailedProgressionMode;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsText;

/**
 * @author GuillaumeVDN
 */
public final class ScoreboardManagerOneQuest extends ScoreboardManager {

	public ScoreboardManagerOneQuest() {
		super(ScoreboardMode.ONE_QUEST);
	}

	@Override
	public Consumer<ScoreboardBuilder> buildUpdater(Player player) {
		return builder -> {
			Quest quest = UserQC.forCached(player, user -> user.getDisplaySortedCachedActiveQuestForScoreboard(player), null);
			// title
			builder.title(TextQC.textScoreboarOneQuestTitle
					.replace(player)
					.replace("{quest}", () -> quest == null ? ConfigGCore.unknownPlaceholderResult : quest.getModel().getDisplayName().parse(Replacer.justPlayer(player)))
					.parseLine());
			// content
			if (quest != null) {
				builder.addAll(TextQC.textScoreboardOneQuestContent
						.replace(quest)
						.replace(player)
						.replace("{detailed_progression}", () -> QuestUtilsText.buildBranchesProgression(DetailedProgressionMode.SCOREBOARD, false, quest))
						.parseLines());
			}
			// no content
			else {
				builder.addAll(TextQC.textScoreboardOneQuestContentNone.replace(player).parseLines());
			}
		};
	}

}
