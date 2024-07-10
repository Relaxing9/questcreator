package com.guillaumevdn.questcreator.command;

import org.bukkit.OfflinePlayer;

import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.data.user.setting.ToggleSetting;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorActionbar extends AbstractUserManipulationCommand {

	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorActionbar() {
		super(PermissionQC.inst().questcreatorCommandActionbar, PermissionQC.inst().questcreatorCommandActionbarOthers,
				TextQC.commandDescriptionQuestcreatorActionbar, ConfigQC.commandsAliasesActionbar, false);
	}

	@Override
	protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
		ToggleSetting.ACTIONBAR.toggle(user);
		(user.isActionbarToggle() ? TextQC.messageCommandQuestcreatorActionbarToggleOn : TextQC.messageCommandQuestcreatorActionbarToggleOff).send(target,
				call.getSender(), parameterSilent.has(call));
	}

}
