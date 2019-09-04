package com.guillaumevdn.questcreator.commands;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.module.gui.RankingGUI;

public class ArgRanking extends CommandArgument {

	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_RANKING_OTHERS, false, false);
	private static final Param paramCategory = new Param(Utils.asList("category", "cat"), "category", QCPerm.QUESTCREATOR_COMMAND_RANKING_SPECIFIC, false, false);

	public ArgRanking() {
		super(QuestCreator.inst(), Utils.asList("ranking", "rank", "points"), "open the ranking menu", QCPerm.QUESTCREATOR_COMMAND_RANKING, false, paramPlayer, paramCategory);
	}

	@Override
	public void perform(CommandCall call) {
		Player target = paramPlayer.getPlayer(call, true);
		if (target != null) {
			String pointsCategory = paramCategory.has(call) ? paramCategory.getString(call) : QuestCreator.inst().getConfiguration().getString("gui.default_ranking_gui", "example");
			if (pointsCategory != null) {
				new RankingGUI(target, pointsCategory).open(target);
			}
		}
	}

}
