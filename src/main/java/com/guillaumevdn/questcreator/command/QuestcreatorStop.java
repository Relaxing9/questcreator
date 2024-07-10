package com.guillaumevdn.questcreator.command;

import java.util.List;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.command.ArgumentModel;
import com.guillaumevdn.questcreator.lib.gui.ModelSelectGUI;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.Quest;
import com.guillaumevdn.questcreator.lib.quest.QuestStopCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStop;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorStop extends AbstractUserManipulationCommand {

	private ArgumentModel argumentModel = addArgument(new ArgumentModel(NeedType.OPTIONAL, false, null, TextQC.commandParameterUsageModel));
	private Parameter parameterAll = addParameter(false, PermissionQC.inst().questcreatorCommandStopAll, "all");
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");

	public QuestcreatorStop() {
		super(PermissionQC.inst().questcreatorCommandStop, PermissionQC.inst().questcreatorCommandStopOthers, TextQC.commandDescriptionQuestcreatorStop,
				ConfigQC.commandsAliasesStop, true);
		setIncompatible(argumentModel, parameterAll);
	}

	@Override
	protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
		ElementModel model = argumentModel.get(call);
		boolean all = parameterAll.has(call);
		boolean silent = parameterSilent.has(call);
		// all
		if (all) {
			if (user.getActiveQuests().isEmpty()) {
				TextQC.messageCommandQuestcreatorStopEmpty.send(call);
			} else {
				for (Quest quest : user.getCachedActiveQuests()) {
					attemptStopAndNotify(quest, target, call, silent);
				}
			}
		}
		// not all
		else {
			// no model
			if (model == null) {
				List<Quest> cached = user.getCachedActiveQuests();
				if (call.getSenderPlayer() != null && !cached.isEmpty() && target.isOnline() /* otherwise won't work, data will be unloaded */) {
					ModelSelectGUI.openQuests(cached, call.getSenderPlayer(), Replacer.justPlayer(call.getSenderPlayer()),
							q -> attemptStopAndNotify(q, target, call, silent), () -> TextQC.messageCommandQuestcreatorStopEmpty.send(call));
				} else {
					TextQC.messageCommandQuestcreatorStopEmpty.send(call);
				}
			}
			// specified model
			else {
				Quest quest = user.getCachedActiveQuest(model.getId());
				if (quest == null) {
					TextQC.messageCommandQuestcreatorStopEmpty.send(call);
				} else {
					attemptStopAndNotify(quest, target, call, silent);
				}
			}
		}
	}

	private static void attemptStopAndNotify(Quest quest, OfflinePlayer target, CommandCall call, boolean silent) {
		Player sender = call.getSenderPlayer();
		boolean force = sender == null || !sender.equals(target) || PermissionQC.inst().questcreatorAdmin.has(sender);

		if (QuestUtilsFlowStop.attemptStopOrLeave(quest, target.getUniqueId(), QuestStopCause.COMMAND, force)) {
			TextQC.messageCommandQuestcreatorStopped
					.replace("{quest}", () -> quest.getModel().getDisplayName().parse(Replacer.justPlayer(target.getPlayer())).orNull())
					.send(target, call.getSender(), silent);
		} else {
			TextQC.messageCommandQuestcreatorStopCouldnt
					.replace("{quest}", () -> quest.getModel().getDisplayName().parse(Replacer.justPlayer(target.getPlayer())).orNull())
					.send(target, call.getSender(), silent);
		}
	}

}
