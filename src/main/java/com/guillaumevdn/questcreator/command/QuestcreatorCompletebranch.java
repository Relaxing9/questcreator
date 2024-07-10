package com.guillaumevdn.questcreator.command;

import org.bukkit.OfflinePlayer;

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
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.Quest;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorCompletebranch extends AbstractUserManipulationCommand {

	private ArgumentModel argumentModel = addArgument(new ArgumentModel(NeedType.REQUIRED, false, null, TextQC.commandParameterUsageModel));
	private ArgumentBranch argumentBranch = addArgument(new ArgumentBranch(NeedType.REQUIRED, false, null, TextQC.commandParameterUsageBranch, argumentModel));
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorCompletebranch() {
		super(PermissionQC.inst().questcreatorCommandCompletebranch, null, TextQC.commandDescriptionQuestcreatorCompletebranch,
				ConfigQC.commandsAliasesCompletebranch, true);
	}

	@Override
	protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
		ElementModel model = argumentModel.get(call);
		ElementBranch elementBranch = argumentBranch.get(call);
		boolean silent = parameterSilent.has(call);
		// has active quest
		Quest quest = user.getCachedActiveQuest(model.getId());
		if (quest != null) {
			Branch branch = quest.getBranch(elementBranch.getId());
			if (branch != null) {
				branch.getObjectProgression().forEach((__, prog) -> prog.completeAll());
			}
			// notify
			TextQC.messageCommandQuestcreatorCompleteBranch.replace("{quest}", () -> model.getDisplayName().parse(quest))
					.replace("{branch}", () -> elementBranch.getId()).send(target, call.getSender(), silent);
		}
		// hasn't active quest
		else {
			TextQC.messageCommandQuestcreatorCompleteBranchNoQuest.send(call);
		}
	}

}
