package com.guillaumevdn.questcreator.command;

import org.bukkit.OfflinePlayer;

import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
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
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.goto_.GotoType;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.element.ElementQuestObject;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlow;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorGoto extends AbstractUserManipulationCommand {

	private ArgumentModel argumentModel = addArgument(new ArgumentModel(NeedType.REQUIRED, false, null, TextQC.commandParameterUsageModel));
	private ArgumentBranch argumentBranch = addArgument(new ArgumentBranch(NeedType.REQUIRED, false, null, TextQC.commandParameterUsageBranch, argumentModel));
	private ArgumentObject argumentObject = addArgument(new ArgumentObject(NeedType.OPTIONAL, false, null, TextQC.commandParameterUsageObject, argumentBranch));
	private ArgumentBranch argumentStopBranch = addArgument(
			new ArgumentBranch(NeedType.OPTIONAL, false, null, TextQC.commandParameterUsageModel, argumentModel));
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorGoto() {
		super(PermissionQC.inst().questcreatorCommandGoto, null, TextQC.commandDescriptionQuestcreatorGoto, ConfigQC.commandsAliasesGoto, true);
	}

	@Override
	protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
		ElementModel model = argumentModel.get(call);
		ElementBranch branch = argumentBranch.get(call);
		ElementQuestObject object = argumentObject.get(call) == null ? null : argumentObject.get(call).getActualValue();
		ElementBranch stopBranch = argumentStopBranch.get(call);
		boolean silent = parameterSilent.has(call);
		// has active quest
		Quest quest = user.getCachedActiveQuest(model.getId());
		if (quest != null) {
			// goto branch
			Branch fromBranch = quest.getBranch(branch.getId());
			if (object != null) {
				if (fromBranch == null) {
					QuestUtilsFlow.applyGoto(quest, fromBranch, null, new Goto(GotoType.BRANCH, CollectionUtils.asList(branch.getId())), null,
							QuestStopCause.COMMAND);
				}
				QuestUtilsFlow.applyGoto(quest, fromBranch, null, new Goto(GotoType.OBJECT, CollectionUtils.asList(object.getId())), null,
						QuestStopCause.COMMAND);
			}
			// goto branch
			else {
				QuestUtilsFlow.applyGoto(quest, fromBranch, null, new Goto(GotoType.BRANCH, CollectionUtils.asList(branch.getId())), null,
						QuestStopCause.COMMAND);
			}
			// stop branch
			if (stopBranch != null) {
				Branch stop = quest.getBranch(stopBranch.getId());
				if (stop != null) {
					QuestUtilsFlow.applyGoto(quest, stop, null, null, null, QuestStopCause.COMMAND); // applying a null goto with a branch will stop it anyways
				}
			}
			// notify
			TextQC.messageCommandQuestcreatorGoto.replace("{quest}", () -> model.getDisplayName().parse(quest)).send(target, call.getSender(), silent);
		}
		// hasn't active quest
		else {
			TextQC.messageCommandQuestcreatorGotoNoQuest.send(call);
		}
	}

}
