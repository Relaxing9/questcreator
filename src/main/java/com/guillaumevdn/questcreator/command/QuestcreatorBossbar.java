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
public final class QuestcreatorBossbar extends AbstractUserManipulationCommand {

	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorBossbar() {
		super(PermissionQC.inst().questcreatorCommandBossbar, PermissionQC.inst().questcreatorCommandBossbarOthers,
				TextQC.commandDescriptionQuestcreatorBossbar, ConfigQC.commandsAliasesBossbar, false);
	}

	@Override
	protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
		ToggleSetting.BOSSBAR.toggle(user);
		(user.isBossbarToggle() ? TextQC.messageCommandQuestcreatorBossbarToggleOn : TextQC.messageCommandQuestcreatorBossbarToggleOff).send(target,
				call.getSender(), parameterSilent.has(call));
	}

}
