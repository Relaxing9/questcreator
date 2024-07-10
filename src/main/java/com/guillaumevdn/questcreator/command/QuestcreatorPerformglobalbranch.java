package com.guillaumevdn.questcreator.command;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.collection.CollectionUtils;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentPlayer;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentString;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.lib.branch.element.ElementBranch;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorPerformglobalbranch extends Subcommand {

	private ArgumentPlayer argumentTarget = addArgumentPlayer(NeedType.REQUIRED, false, null, TextGeneric.commandParameterUsageTarget, true);
	private ArgumentString argumentBranch = addArgumentString(NeedType.REQUIRED, false, null, TextQC.commandParameterUsageObject);

	public QuestcreatorPerformglobalbranch() {
		super(false, PermissionQC.inst().questcreatorCommandPerformglobalbranch, TextQC.commandDescriptionQuestcreatorPerformglobalbranch,
				ConfigQC.commandsAliasesPerformglobalbranch);
	}

	@Override
	public void perform(CommandCall call) {
		Player target = argumentTarget.get(call);
		ElementBranch branch = ConfigQC.globalBranches.getElement(argumentBranch.get(call)).orNull();
		if (branch == null) {
			TextQC.messageCommandQuestcreatorRunglobalbranchUnknown.replace("{branch}", () -> argumentBranch.get(call)).send(call.getSender());
			return;
		}
		List<Player> plList = CollectionUtils.asList(CollectionUtils.asList(target));
		branch.getObjects().values()
				.forEach(object -> object.getActualValue().attemptToPerformInstantEffects(plList, Replacer.justPlayer(target), null, null, null, null, null));
	}

}
