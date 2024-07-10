package com.guillaumevdn.questcreator.command;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentPlayer;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.WorkerQC;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorLogspam extends Subcommand {

	private ArgumentPlayer argumentTarget = addArgumentPlayer(NeedType.REQUIRED, false, null, TextGeneric.commandParameterUsageTarget, true);

	public QuestcreatorLogspam() {
		super(false, PermissionQC.inst().questcreatorCommandLogspam, TextQC.commandDescriptionQuestcreatorLogspam, ConfigQC.commandsAliasesLogspam);
	}

	@Override
	public void perform(CommandCall call) {
		Player target = argumentTarget.get(call);
		boolean toggled = WorkerQC.inst().toggleLogSpam(target);
		(toggled ? TextQC.messageCommandQuestcreatorLogspamToggleOn : TextQC.messageCommandQuestcreatorLogspamToggleOff)
				.replace("{player}", () -> target.getName()).send(call.getSender());
	}

}
