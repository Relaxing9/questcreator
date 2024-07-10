package com.guillaumevdn.questcreator.command;

import java.util.stream.Collectors;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentFixed;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentPlayer;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsCheckResult;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsContext;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsPreconditions;
import com.guillaumevdn.questcreator.lib.queue.QueuedQuest;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorQueue extends Subcommand {

	private ArgumentPlayer argumentTarget = addArgumentPlayer(NeedType.REQUIRED, false, PermissionQC.inst().questcreatorCommandQueueOthers,
			TextGeneric.commandParameterUsageTarget, true);
	private ArgumentFixed paramQuit = addArgumentFixed(NeedType.OPTIONAL, true, PermissionQC.inst().questcreatorCommandQueueLeave, "leave", "quit", "stop");
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorQueue() {
		super(false, PermissionQC.inst().questcreatorCommandQueue, TextQC.commandDescriptionQuestcreatorQueue, ConfigQC.commandsAliasesQueue);
	}

	@Override
	public void perform(CommandCall call) {
		Player target = argumentTarget.get(call);
		boolean silent = parameterSilent.has(call);
		// no queue
		QueuedQuest quest = WorkerQC.inst().getQueuedQuest(target);
		if (quest == null) {
			TextQC.messageCommandQuestcreatorQueueNone.send(target, call.getSender(), silent);
			return;
		}
		// quit
		if (paramQuit.has(call)) {
			if (WorkerQC.inst().dequeueQuest(quest) != -1) {
				TextQC.messageQueueLeave.replace("{quest}", () -> quest.getModel().getDisplayName().parse(quest).orNull()).send(quest.getParty());
			}
		}
		// display
		else {
			Replacer replacer = Replacer.of("{quest}", () -> quest.getModel().getDisplayName().parse(quest).orElse(quest.getModelId()))
					.with("{players}",
							() -> StringUtils.toTextString(", ", quest.getParty().getAllPlayers().stream().map(Player::getName).collect(Collectors.toList())))
					.with("{position}", () -> WorkerQC.inst().getQueuedQuestPosition(quest))
					.with("{max}", () -> WorkerQC.inst().getQueuedQuestSize(quest.getModel().getId()));
			// can start quest
			PreconditionsCheckResult result = QuestUtilsPreconditions.check(PreconditionsContext.CHECK_IF_CAN_START_FROM_QUEUE, quest.getModel(),
					quest.getParty());
			if (result.getResult().equals(PreconditionsCheckResult.Result.VALID)) {
				TextQC.messageCommandQuestcreatorQueueActive.replace(replacer).send(target, call.getSender(), silent);
			}
			// can't start quest, add extra error
			else {
				replacer.with("{error}", () -> result.buildErrors());
				TextQC.messageCommandQuestcreatorQueueActiveError.replace(replacer).send(target, call.getSender(), silent);
			}

		}
	}

}
