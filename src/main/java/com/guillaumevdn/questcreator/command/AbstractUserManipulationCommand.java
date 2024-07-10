package com.guillaumevdn.questcreator.command;

import java.util.List;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Subcommand;
import com.guillaumevdn.gcore.lib.command.argument.ArgumentOfflinePlayer;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.Text;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.integration.bungeecord.BungeeHandler;

/**
 * @author GuillaumeVDN
 */
public abstract class AbstractUserManipulationCommand extends Subcommand {

	private final ArgumentOfflinePlayer argumentTarget;
	private final boolean withQuests;

	public AbstractUserManipulationCommand(Permission permission, Permission permissionOthers, Text description, List<String> aliases, boolean withQuests) {
		super(false, permission, description, aliases);
		this.argumentTarget = addArgumentOfflinePlayer(NeedType.REQUIRED, false, permissionOthers, TextGeneric.commandParameterUsageTarget, true);
		this.withQuests = withQuests;
	}

	@Override
	public final void perform(CommandCall call) {
		OfflinePlayer target = argumentTarget.get(call);
		// online
		Player targetOnline = PlayerUtils.getOnline(target);
		if (targetOnline != null) {
			UserQC.forCached(targetOnline, user -> perform(call, target, user));
		}
		// offline
		else {
			Runnable perform = () -> {
				if (withQuests) {
					UserQC.processWithQuests(target.getUniqueId(), user -> perform(call, target, user));
				} else {
					UserQC.process(target.getUniqueId(), user -> perform(call, target, user));
				}
			};
			if (BungeeHandler.inst() != null && !target.isOnline()) {
				BungeeHandler.inst().makeSurePlayerIsOffline(target.getName(), perform,
						() -> TextQC.messageCommandQuestcreatorBungeePlayerIsntOffline.send(call.getSender()));
			} else {
				perform.run();
			}
		}
	}

	protected abstract void perform(CommandCall call, OfflinePlayer target, UserQC user);

}
