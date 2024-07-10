package com.guillaumevdn.questcreator.command;

import org.bukkit.OfflinePlayer;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentInteger;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentInteger.TabCompleteMode;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.command.ArgumentModel;
import com.guillaumevdn.questcreator.lib.model.ElementModel;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorSetpooltokens extends AbstractUserManipulationCommand {

	private ArgumentModel argumentModel = addArgument(new ArgumentModel(NeedType.REQUIRED, false, null, TextQC.commandParameterUsageModel));
	private ArgumentInteger argumentAmount = addArgumentInteger(NeedType.REQUIRED, false, null, TextGeneric.commandParameterUsageOperation,
			TabCompleteMode._1_2_5_10);
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorSetpooltokens() {
		super(PermissionQC.inst().questcreatorCommandSetpooltokens, null, TextQC.commandDescriptionQuestcreatorSetpooltokens,
				ConfigQC.commandsAliasesSetpooltokens, false);
	}

	@Override
	protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
		ElementModel model = argumentModel.get(call);
		int amount = argumentAmount.get(call);
		boolean silent = parameterSilent.has(call);
		user.getQuestPools().setActualTokens(user, model.getId(), amount);
		TextQC.messageCommandQuestcreatorSetpooltokens.replace("{quest}", () -> model.getDisplayName().parse(Replacer.justPlayer(target.getPlayer())).orNull())
				.send(target, call.getSender(), silent);
	}

}
