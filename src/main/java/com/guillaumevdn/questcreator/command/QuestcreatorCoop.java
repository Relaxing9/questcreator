package com.guillaumevdn.questcreator.command;

import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentFixed;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.coop.Coop;
import com.guillaumevdn.questcreator.lib.coop.CoopUtils;
import com.guillaumevdn.questcreator.lib.gui.ModelSelectGUI;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStop;

/**
 * @author GuillaumeVDN
 */

public final class QuestcreatorCoop extends Subcommand {

	private ArgumentFixed argumentLeave = addArgumentFixed(NeedType.OPTIONAL, true, PermissionQC.inst().questcreatorCommandCoopLeave, "leave", "quit");

	public QuestcreatorCoop() {
		super(true, PermissionQC.inst().questcreatorCommandCoop, TextQC.commandDescriptionQuestcreatorCoop, ConfigQC.commandsAliasesCoop);
	}

	@Override
	public void perform(CommandCall call) {
		Player player = call.getSenderPlayer();
		// leave
		if (argumentLeave.has(call)) {
			UserQC.forCached(player, user -> {
				ModelSelectGUI.openQuests(
						user.cachedActiveQuestsStreamResult(str -> str.filter(q -> !q.getLeader().equals(player.getUniqueId())).collect(Collectors.toList())),
						player, Replacer.justPlayer(player), quest -> {
							if (QuestUtilsFlowStop.attemptLeave(quest, player.getUniqueId())) {
								TextQC.messageCommandQuestcreatorCoopLeaveLeft.replace("{quest}", () -> quest.getModel().getDisplayName().parse(quest).orNull())
										.send(player);
							} else {
								TextQC.messageCommandQuestcreatorCoopLeaveCouldnt
										.replace("{quest}", () -> quest.getModel().getDisplayName().parse(quest).orNull()).send(player);
							}
						}, () -> TextQC.messageCommandQuestcreatorCoopLeaveEmpty.send(call));
			});
		}
		// not leave (yes)
		else {
			// has coop quest
			Coop coop = WorkerQC.inst().getCoop(player);
			if (coop != null) {
				(coop.getParty().getLeader().equals(player) ? coop.getGuiLeader() : coop.getGuiCoop()).openFor(player, null);
			}
			// accepting coop quest
			else {
				coop = WorkerQC.inst().getCoopWhereInvited(player);
				if (coop == null) {
					TextQC.messageCommandQuestcreatorCoopNotInvited.send(player);
				} else {
					CoopUtils.attemptToJoinCoop(coop, player, false);
				}
			}
		}
	}

}
