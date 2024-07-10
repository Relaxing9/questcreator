package com.guillaumevdn.questcreator.command;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.OfflinePlayer;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentInteger;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentInteger.TabCompleteMode;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.QuestHistoryElement;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;
import com.guillaumevdn.questcreator.lib.command.ArgumentModel;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.object.element.QuestObjectNode;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;
import com.guillaumevdn.questcreator.lib.quest.QuestPathObject;
import com.guillaumevdn.questcreator.lib.quest.QuestStartCause;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorComplete extends AbstractUserManipulationCommand {

	private ArgumentModel argumentModel = addArgument(new ArgumentModel(NeedType.REQUIRED, false, null, TextQC.commandParameterUsageModel));
	private ArgumentInteger argumentAmount = addArgumentInteger(NeedType.REQUIRED, false, null, TextGeneric.commandParameterUsageOperation,
			TabCompleteMode._1_2_5_10);
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorComplete() {
		super(PermissionQC.inst().questcreatorCommandComplete, null, TextQC.commandDescriptionQuestcreatorComplete, ConfigQC.commandsAliasesComplete, false);
	}

	@Override
	protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
		ElementModel model = argumentModel.get(call);
		int amount = argumentAmount.get(call);
		boolean silent = parameterSilent.has(call);

		// make entry
		List<QuestPathObject> followedPath = new ArrayList<>();
		for (ElementBranch branch : model.getBranches().getActualValues()) {
			for (QuestObjectNode object : branch.getObjects().values()) {
				followedPath.add(new QuestPathObject(branch.getId(), object.getId(), null));
			}
		}

		// add entry
		long now = System.currentTimeMillis();
		for (int i = 0; i < amount; ++i) {
			user.getQuestHistory().addElement(user, new QuestHistoryElement(model.getId(), CollectionUtils.asList(target.getUniqueId()), followedPath, now, now,
					0L, QuestStartCause.COMMAND, QuestStopCause.COMMAND, QuestEndType.SUCCESS));
		}

		// notify
		int compl = user.getQuestHistory().countElements(model.getId(), CollectionUtils.asList(QuestEndType.SUCCESS));
		TextQC.messageCommandQuestcreatorComplete.replace("{quest}", () -> model.getDisplayName().parse(Replacer.justPlayer(target.getPlayer())).orNull())
				.replace("{amount}", () -> compl).replace("{plural}", () -> StringUtils.pluralize(compl)).send(target, call.getSender(), silent);
	}

}
