package com.guillaumevdn.questcreator.command;

import java.util.List;
import java.util.stream.Collectors;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.TextGeneric;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.argument.Parameter;
import com.guillaumevdn.gcore.lib.object.NeedType;
import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.string.placeholder.Replacer;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.PermissionQC;
import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.lib.command.ArgumentModel;
import com.guillaumevdn.questcreator.lib.coop.Party;
import com.guillaumevdn.questcreator.lib.coop.PartyUtils;
import com.guillaumevdn.questcreator.lib.gui.ModelSelectGUI;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsContext;
import com.guillaumevdn.questcreator.lib.quest.QuestStartCause;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStart;

/**
 * @author GuillaumeVDN
 */
public final class QuestcreatorStart extends AbstractUserManipulationCommand {

	private ArgumentModel argumentModel = addArgument(new ArgumentModel(NeedType.OPTIONAL, false, null, TextQC.commandParameterUsageModel));
	private Parameter parameterSilent = addParameter(false, PermissionQC.inst().questcreatorCommandSilent, "silent", "s");
	private Parameter parameterCoop = addParameter(false, PermissionQC.inst().questcreatorCommandStartCoop, "coop");

	public QuestcreatorStart() {
		super(PermissionQC.inst().questcreatorCommandStart, PermissionQC.inst().questcreatorCommandStartOthers, TextQC.commandDescriptionQuestcreatorStart,
				ConfigQC.commandsAliasesStart, true);
	}

	@Override
	protected void perform(CommandCall call, OfflinePlayer target, UserQC user) {
		ElementModel model = argumentModel.get(call);
		boolean silent = parameterSilent.has(call);
		boolean coop = parameterCoop.has(call);
		// no model
		if (model == null) {
			List<ElementModel> models = call.getSenderPlayer() == null ? null
					: ConfigQC.models.values().stream().filter(m -> user.getActiveQuest(m.getId()) == null).collect(Collectors.toList());
			if (models != null && !models.isEmpty() && target.isOnline() /* otherwise it won't work, data will be unloaded */) {
				ModelSelectGUI.open(models, call.getSenderPlayer(), Replacer.justPlayer(call.getSenderPlayer()),
						m -> startQuest(user, m, target, call, silent, coop), () -> TextQC.messageCommandQuestcreatorResetEmpty.send(call));
			} else {
				TextQC.messageCommandQuestcreatorStartEmpty.send(call);
			}
		}
		// specified model
		else {
			startQuest(user, model, target, call, silent, coop);
		}
	}

	private void startQuest(UserQC user, ElementModel model, OfflinePlayer target, CommandCall call, boolean silent, boolean coop) {
		// specific permission for model
		Permission perm = model.getPermissionStartCommandRestriction().parse(Replacer.ofPlayer(() -> target.getPlayer())).orNull();
		if (perm != null && !perm.has(call.getSender())) {
			TextGeneric.messageNoPermission.send(target, call.getSender(), silent);
			return;
		}
		// start
		if (target.isOnline()) {
			doStartOnline(user, model, target.getPlayer(), call, silent, coop);
		} else {
			if (user.getActiveQuest(model.getId()) == null) {
				QuestUtilsFlowStart.doStartQuest(model, target, QuestStartCause.COMMAND);
				TextQC.messageCommandQuestcreatorStarted
						.replace("{quest}", () -> model.getDisplayName().parse(Replacer.justPlayer(call.getSenderPlayer())).orNull())
						.send(target, call.getSender(), silent);
			} else {
				TextQC.messageCommandQuestcreatorStartCouldnt
						.replace("{quest}", () -> model.getDisplayName().parse(Replacer.justPlayer(call.getSenderPlayer())).orNull())
						.send(target, call.getSender(), silent);
			}
		}
	}

	private void doStartOnline(UserQC user, ElementModel model, Player target, CommandCall call, boolean silent, boolean coop) {
		Replacer replacer = Replacer.justPlayer(target);
		final boolean started = coop && model.getMaxPlayers().parse(replacer).orElse(1) != 1
				? QuestUtilsFlowStart.attemptInitCoopOrNotifyErrors(model, PartyUtils.getPartyOrSolo(target), QuestStartCause.COMMAND)
				: QuestUtilsFlowStart.attemptStartOrNotifyErrors(model, new Party(target), PreconditionsContext.CHECK_IF_CAN_START_OR_QUEUE,
						QuestStartCause.COMMAND);
		if (started) {
			TextQC.messageCommandQuestcreatorStarted.replace("{quest}", () -> model.getDisplayName().parse(replacer).orNull()).send(target, call.getSender(),
					silent);
		} else {
			TextQC.messageCommandQuestcreatorStartCouldnt.replace("{quest}", () -> model.getDisplayName().parse(replacer).orNull()).send(target,
					call.getSender(), silent);
		}
	}

}
