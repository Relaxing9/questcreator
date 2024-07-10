package com.guillaumevdn.questcreator.command;

import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;

/**
 * @author GuillaumeVDN
 */

public final class QuestcreatorList extends Subcommand {

	public QuestcreatorList() {
		super(false, PermissionQC.inst().questcreatorCommandList, TextQC.commandDescriptionQuestcreatorList, ConfigQC.commandsAliasesList);
	}

	@Override
	public void perform(CommandCall call) {
		if (ConfigQC.models.isEmpty()) {
			TextQC.messageCommandQuestcreatorListEmpty.send(call);
		} else {
			TextQC.messageCommandQuestcreatorListHeader.send(call);
			ConfigQC.models.values().forEach(model -> TextQC.messageCommandQuestcreatorListElement.replace("{id}", () -> model.getId())
					.replace("{name}", () -> model.getDisplayName().parse(Replacer.justPlayer(call.getSenderPlayer()))).send(call));
		}
	}

}
