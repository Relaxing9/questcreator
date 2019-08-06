package com.guillaumevdn.questcreator.commands;

import java.util.List;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QCPerm;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.StopCause;
import com.guillaumevdn.questcreator.module.gui.ActiveQuestSelectorGUI;
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.QCUtils;
import com.guillaumevdn.questcreator.util.QuestOperator;

public class ArgStop extends CommandArgument {

	private static final Param paramAll = new Param(Utils.asList("all"), null, QCPerm.QUESTCREATOR_COMMAND_STOP_ALL, false, false);
	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), "id", null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_STOP_OTHERS, false, false);
	private static final Param paramSilent = new Param(Utils.asList("silent", "s"), null, QCPerm.QUESTCREATOR_COMMAND_SILENT, false, false);

	static {
		paramAll.setIncompatibleWith(paramQuest);
		paramQuest.setIncompatibleWith(paramAll);
	}

	public ArgStop() {
		super(QuestCreator.inst(), Utils.asList("stop", "cancel"), "cancel a quest", QCPerm.QUESTCREATOR_COMMAND_STOP, false, paramAll, paramQuest, paramPlayer, paramSilent);
	}

	@Override
	protected void perform(final CommandCall call) {
		// get target
		final OfflinePlayer target = paramPlayer.getOfflinePlayer(call, true);
		if (target != null) {
			final CommandSender sender = call.getSender();
			// stop all
			if (paramAll.has(call)) {
				// ensure permission
				if (!paramAll.ensureAuthorization(call)) {
					return;
				}
				// stop
				stop(call, sender, target, true, null);
			}
			// stop a specific quest
			else {
				// has specified argument
				if (paramQuest.has(call)) {
					Model model = paramQuest.get(call, QuestCreator.MODEL_PARSER);
					if (model != null) {
						stop(call, sender, target, false, model);
					}
				}
				// pick param
				else {
					stop(call, sender, target, false, null);
				}
			}
		}
	}

	private void stop(final CommandCall call, final CommandSender sender, final OfflinePlayer target, final boolean all, final Model model) {
		// get quests
		final UserInfo info = new UserInfo(target);
		final boolean self = sender.getName().equalsIgnoreCase(target.getName());
		final boolean admin = paramPlayer.has(call);
		final boolean silent = paramSilent.has(call);
		new QuestOperator(info) {
			@Override
			protected void process(QCUser user, final List<Quest> quests) {
				// stop all
				if (all) {
					// no quests
					if (quests.isEmpty()) {
						QCLocale.MSG_QUESTCREATOR_NOACTIVEQUEST.send(sender, "{player}", target.getName());
						return;
					}
					// stop all
					else {
						for (Quest quest : quests) {
							// can't stop
							if (!admin && (target instanceof Player ? !quest.getModel().getAllowStop((Player) sender) : true) && !QCPerm.QUESTCREATOR_ADMIN.has(sender)) {
								QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(sender, "{quest}", quest.getModel().getName(target.getPlayer()));
								continue;
							}
							// stop
							quest.stop(admin ? StopCause.COMMAND : StopCause.COMMAND_ADMIN, false, false, true);
							QCLocale.MSG_QUESTCREATOR_STOPQUEST.send(sender, "{player}", target.getName(), "{quest}", quest.getModel().getName(target.getPlayer()));
							if (!self && !silent) QCLocale.MSG_QUESTCREATOR_STOPQUESTBY.send(target, "{player}", sender.getName(), "{quest}", quest.getModel().getName(target.getPlayer()));
						}
					}
				}
				// stop
				else {
					// select model
					if (model == null) {
						if (call.ensureSenderIsPlayer()) {
							new ActiveQuestSelectorGUI(target, QCLocale.MISC_QUESTCREATOR_STOPQUESTGUINAME.getLine(), quests) {
								@Override
								public void onSelect(Quest quest) {
									stopQuest(call, sender, target, quests, quest, silent);
								}
							}.open(call.getSenderAsPlayer());
						}
					}
					// has model
					else {
						// not active quest
						Quest quest = QCUtils.getActiveQuest(quests, model.getId());
						if (quest == null) {
							QCLocale.MSG_QUESTCREATOR_NOTACTIVEQUEST.send(sender, "{player}", target.getName(), "{quest}", target instanceof Player ? model.getName((Player) target) : model.getId());
							return;
						}
						// stop quest
						stopQuest(call, sender, target, quests, quest, silent);
					}
				}
			}
		}.operate();
	}

	private void stopQuest(CommandCall call, CommandSender sender, OfflinePlayer target, List<Quest> quests, Quest quest, boolean silent) {
		final boolean self = sender.getName().equalsIgnoreCase(target.getName());
		final boolean admin = paramPlayer.has(call);
		// can't stop
		if (!admin && (target instanceof Player ? !quest.getModel().getAllowStop((Player) sender) : true) && !QCPerm.QUESTCREATOR_ADMIN.has(sender)) {
			QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(sender, "{quest}", target instanceof Player ? quest.getModel().getName((Player) target) : quest.getModelId());
			return;
		}
		// cancel
		quest.stop(admin ? StopCause.COMMAND : StopCause.COMMAND_ADMIN, false, false, true);
		QCLocale.MSG_QUESTCREATOR_STOPQUEST.send(sender, "{player}", target.getName(), "{quest}", target instanceof Player ? quest.getModel().getName((Player) target) : quest.getModel().getId());
		if (!self && !silent) QCLocale.MSG_QUESTCREATOR_STOPQUESTBY.send(target, "{player}", sender.getName(), "{quest}", target instanceof Player ? quest.getModel().getName((Player) target) : quest.getModel().getId());
	}

}
