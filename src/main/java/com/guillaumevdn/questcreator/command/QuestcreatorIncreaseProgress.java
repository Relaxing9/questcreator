package com.guillaumevdn.questcreator.command;

import org.bukkit.OfflinePlayer;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentDouble;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentInteger.TabCompleteMode;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentString;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
import com.guillaumevdn.gcore.lib.concurrency.RWDoublePair;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;
import com.guillaumevdn.questcreator.lib.command.ArgumentBranch;
import com.guillaumevdn.questcreator.lib.command.ArgumentModel;
import com.guillaumevdn.questcreator.lib.command.ArgumentObject;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.ObjectProgression;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlow;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorIncreaseProgress extends AbstractUserManipulationCommand {

	private ArgumentDouble argumentAmount = addArgumentDouble(NeedType.REQUIRED, false, null, TextGeneric.commandParameterUsageAmount,
			TabCompleteMode._1_2_5_10);
	private ArgumentModel argumentModel = addArgument(new ArgumentModel(NeedType.REQUIRED, false, null, TextQC.commandParameterUsageModel));
	private ArgumentBranch argumentBranch = addArgument(new ArgumentBranch(NeedType.REQUIRED, false, null, TextQC.commandParameterUsageBranch, argumentModel));
	private ArgumentObject argumentObject = addArgument(new ArgumentObject(NeedType.REQUIRED, false, null, TextQC.commandParameterUsageObject, argumentBranch));
	private ArgumentString partId = addArgumentString(NeedType.OPTIONAL, false, null, TextQC.commandParameterUsagePartId);
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorIncreaseProgress() {
		super(PermissionQC.inst().questcreatorCommandIncreaseProgress, null, TextQC.commandDescriptionQuestcreatorProgress,
				ConfigQC.commandsAliasesIncreaseProgress, true);
	}

	@Override
	protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
		ElementModel model = argumentModel.get(call);
		ElementBranch branch = argumentBranch.get(call);
		ElementQuestObject object = argumentObject.get(call) == null ? null : argumentObject.get(call).getActualValue();
		boolean silent = parameterSilent.has(call);
		String part = partId.get(call);
		if (part == null)
			part = "default";
		Quest quest = user.getCachedActiveQuest(model.getId());
		Branch activeBranch = quest == null ? null : quest.getBranch(branch.getId());
		ObjectProgression prog = activeBranch == null || object == null ? null : activeBranch.getObjectProgression(object.getId());
		RWDoublePair pair = prog == null ? null : prog.getPart(part);
		if (pair == null) {
			TextQC.messageCommandQuestcreatorIncreaseProgressNotFound.send(target, call.getSender(), silent);
		} else {
			pair.alterA(argumentAmount.get(call), true);
			quest.setToSave();
			TextQC.messageCommandQuestcreatorIncreaseProgressIncreased.replace("{progression}", () -> pair.getA() + "/" + pair.getB()).send(target,
					call.getSender(), silent);
			if (pair.aAtLeastB()) {
				QuestUtilsFlow.applyGoto(quest, activeBranch, null, object.getGoto().parse(quest).orNull(), null, QuestStopCause.COMMAND);
			}
		}
	}

}
