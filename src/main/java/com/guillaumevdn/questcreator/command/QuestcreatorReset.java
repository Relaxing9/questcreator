package com.guillaumevdn.questcreator.command;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.player.PlayerUtils;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.command.ArgumentModel;
import com.guillaumevdn.questcreator.lib.gui.ModelSelectGUI;
import com.guillaumevdn.questcreator.lib.journal.JournalUtils;
import com.guillaumevdn.questcreator.lib.model.ElementModel;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorReset extends AbstractUserManipulationCommand {

	private ArgumentModel argumentModel = addArgument(new ArgumentModel(NeedType.OPTIONAL, false, null, TextQC.commandParameterUsageModel));
	private Parameter parameterAll = addParameter(false, null, "all");
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorReset() {
		super(PermissionQC.inst().questcreatorCommandReset, null, TextQC.commandDescriptionQuestcreatorReset, ConfigQC.commandsAliasesReset, false);
		setIncompatible(argumentModel, parameterAll);
	}

	@Override
	protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
		ElementModel model = argumentModel.get(call);
		boolean all = parameterAll.has(call);
		boolean silent = parameterSilent.has(call);
		// all
		if (all) {
			if (user.getQuestHistory().isEmpty()) {
				TextQC.messageCommandQuestcreatorResetEmpty.send(call);
			} else {
				user.getQuestHistory().getModels()
						.forEach(m -> TextQC.messageCommandQuestcreatorReset
								.replace("{quest}", () -> m.getDisplayName().parse(Replacer.justPlayer(target.getPlayer())).orNull())
								.send(target, call.getSender(), silent));
				user.getQuestHistory().clear(user);
			}
		}
		// not all
		else {
			// no model
			if (model == null) {
				if (call.getSenderPlayer() != null && !user.getQuestHistory().getModels().isEmpty()) {
					ModelSelectGUI.open(user.getQuestHistory().getModels(), call.getSenderPlayer(), Replacer.justPlayer(call.getSenderPlayer()),
							m -> resetModel(user, m, target, call, silent), () -> TextQC.messageCommandQuestcreatorResetEmpty.send(call));
				} else {
					TextQC.messageCommandQuestcreatorResetEmpty.send(call);
				}
			}
			// specified model
			else {
				resetModel(user, model, target, call, silent);
			}
		}
	}

	private void resetModel(UserQC user, ElementModel model, OfflinePlayer target, CommandCall call, boolean silent) {
		if (user.getQuestHistory().removeElements(user, model.getId()) != 0) {
			Player online = PlayerUtils.getOnline(target);
			if (online != null) {
				JournalUtils.attemptGive(online);
			}
			TextQC.messageCommandQuestcreatorReset.replace("{quest}", () -> model.getDisplayName().parse(Replacer.justPlayer(target.getPlayer())).orNull())
					.send(target, call.getSender(), silent);
		} else {
			TextQC.messageCommandQuestcreatorResetEmpty.send(call);
		}
	}

}
