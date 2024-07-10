package com.guillaumevdn.questcreator.command;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentPlayer;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.command.ArgumentGUIQC;
import com.guillaumevdn.questcreator.lib.gui.ActiveQuestsGUIInstance;
import com.guillaumevdn.questcreator.lib.gui.element.ElementGUIQC;

public class QuestcreatorMenu extends Subcommand {

	private ArgumentPlayer argumentTarget = addArgumentPlayer(NeedType.OPTIONAL, false, PermissionQC.inst().questcreatorCommandMenuOthers,
			TextGeneric.commandParameterUsageTarget, true);
	private ArgumentGUIQC argumentGUI = addArgument(new ArgumentGUIQC(NeedType.OPTIONAL, false, null, TextQC.commandParameterUsageGUI));
	private Parameter active = addParameter(true, PermissionQC.inst().questcreatorCommandMenuActive, "active", "act");

	public QuestcreatorMenu() {
		super(false, PermissionQC.inst().questcreatorCommandMenu, TextQC.commandDescriptionQuestcreatorMenu, ConfigQC.commandsAliasesMenu);
	}

	@Override
	public void perform(CommandCall call) {
		Player target = argumentTarget.get(call);
		if (target == null) {
			return;
		}

		if (active.has(call)) {
			UserQC.forCached(target, user -> {
				new ActiveQuestsGUIInstance(user, Replacer.of(target)).openFor(target, null);
			});
		} else if (argumentGUI.has(call)) {
			ElementGUIQC gui = argumentGUI.get(call);
			gui.build(Replacer.justPlayer(target)).openFor(target, null);
		} else {
			TextGeneric.messageCommandMissingArgumentFound.replace("{argument}", () -> argumentGUI.getUsage().parseLines())
					.replace("{found}", () -> StringUtils.toTextString(", ", argumentTarget.getUsage().parseLine())).send(call.getSender());
		}
	}

}
