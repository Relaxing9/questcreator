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
public final class QuestcreatorGPS extends AbstractUserManipulationCommand {

	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorGPS() {
		super(PermissionQC.inst().questcreatorCommandGPS, PermissionQC.inst().questcreatorCommandGPSOthers, TextQC.commandDescriptionQuestcreatorGPS,
				ConfigQC.commandsAliasesGPS, false);
	}

	@Override
	protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
		ToggleSetting.GPS.toggle(user);
		(user.isGPSToggle() ? TextQC.messageCommandQuestcreatorGPSToggleOn : TextQC.messageCommandQuestcreatorGPSToggleOff).send(target, call.getSender(),
				parameterSilent.has(call));
	}

}
