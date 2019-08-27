package com.guillaumevdn.questcreator.util;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.util.Pair;
import com.guillaumevdn.gcore.libs.me.tigerhix.lib.scoreboard.common.EntryBuilder;
import com.guillaumevdn.gcore.libs.me.tigerhix.lib.scoreboard.type.Entry;
import com.guillaumevdn.gcore.libs.me.tigerhix.lib.scoreboard.type.ScoreboardHandler;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.quest.Quest;

public class QCScoreboardHandler implements ScoreboardHandler {

	@Override
	public Pair<String, List<Entry>> update(Player player) {
		Quest toSend = QuestCreator.inst().getQuestManager().getScoreboardQuest(player);
		// update
		if (toSend != null) {
			Player leader = toSend.getLeader().toPlayer();
			if (leader != null) {
				String name = toSend.getModel().getName(player);
				String title = QCLocale.MISC_QUESTCREATOR_SCOREBOARDNAME.getLine("{quest}", name);
				EntryBuilder content = new EntryBuilder();
				for (String line : QCLocale.MISC_QUESTCREATOR_SCOREBOARDBODY.getLines(toSend.getMessageReplacers(true, false), "{detailed_progression}", toSend.getDetailedProgression(true, false))) {
					if (line.isEmpty()) {
						content.blank();
					} else {
						content.next(line);
					}
					if (content.size() == 16) break;
				}
				return new Pair<String, List<Entry>>(title.length() < 32 ? title : title.substring(0, 32), content.build());
			}
		}
		// remove
		else {
			if (QuestCreator.inst().getQuestManager().getScoreboards().containsKey(player)) {
				QuestCreator.inst().getQuestManager().removeScoreboard(player);
			}
		}
		// don't update
		return null;
	}

}
