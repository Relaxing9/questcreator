package be.guillaumevdn.questcreator.commands;

import java.util.List;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.QCPerm;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.data.QCUser;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.StopCause;
import be.guillaumevdn.questcreator.module.model.Model;
import be.guillaumevdn.questcreator.util.QCUtils;
import be.guillaumevdn.questcreator.util.QuestOperator;
import be.guillaumevdn.gcore.data.UserInfo;
import be.guillaumevdn.gcore.lib.command.CommandArgument;
import be.guillaumevdn.gcore.lib.command.CommandCall;
import be.guillaumevdn.gcore.lib.command.Param;
import be.guillaumevdn.gcore.lib.util.Utils;

public class ArgStop extends CommandArgument {

	private static final Param paramAll = new Param(Utils.asList("all"), null, QCPerm.QUESTCREATOR_COMMAND_STOP_ALL, false, false);
	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), "id", null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_STOP_OTHERS, false, false);

	static {
		paramAll.setIncompatibleWith(paramQuest);
		paramQuest.setIncompatibleWith(paramAll);
	}

	public ArgStop() {
		super(QuestCreator.inst(), Utils.asList("stop", "cancel"), "cancel a quest", QCPerm.QUESTCREATOR_COMMAND_STOP, false, paramAll, paramQuest, paramPlayer);
	}

	@Override
	protected void perform(final CommandCall call) {
		// get target
		final OfflinePlayer target = paramPlayer.getOfflinePlayer(call, true);
		if (target != null) {
			// get quests
			final UserInfo info = new UserInfo(target);
			new QuestOperator(info) {
				@Override
				protected void process(QCUser user, List<Quest> quests) {
					final CommandSender sender = call.getSender();
					// stop all
					if (paramAll.has(call)) {
						if (!paramAll.ensureAuthorization(call)) {
							return;
						}
						final boolean self = sender.getName().equalsIgnoreCase(target.getName());
						final boolean admin = paramPlayer.has(call);
						// no quests
						if (quests.isEmpty()) {
							QCLocale.MSG_QUESTCREATOR_NOACTIVEQUEST.send(sender, "{player}", target.getName());
							return;
						}
						// stop all
						else {
							for (Quest quest : quests) {
								// can't stop
								if (!admin && !quest.getModel().getAllowStop(target.getPlayer()) && !QCPerm.QUESTCREATOR_ADMIN.has(sender)) {
									QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(sender, "{quest}", quest.getModel().getName(target.getPlayer()));
									continue;
								}
								// stop
								quest.stop(admin ? StopCause.COMMAND : StopCause.COMMAND_ADMIN, false, false, true);
								QCLocale.MSG_QUESTCREATOR_STOPQUEST.send(sender, "{player}", target.getName(), "{quest}", quest.getModel().getName(target.getPlayer()));
								if (!self) QCLocale.MSG_QUESTCREATOR_STOPQUESTBY.send(target, "{player}", sender.getName(), "{quest}", quest.getModel().getName(target.getPlayer()));
							}
						}
					}
					// stop
					else {
						final Player target = paramPlayer.getPlayer(call, true);
						if (target != null) {
							final boolean self = sender.getName().equalsIgnoreCase(target.getName());
							final boolean admin = paramPlayer.has(call);
							// specified model
							Model model = paramQuest.get(call, QuestCreator.MODEL_PARSER);
							if (model != null) {
								// not active quest
								Quest quest = QCUtils.getActiveQuest(quests, model.getId());
								if (quest == null) {
									QCLocale.MSG_QUESTCREATOR_NOTACTIVEQUEST.send(sender, "{player}", target.getName(), "{quest}", model.getName(target));
									return;
								}
								// can't stop
								if (!admin && !quest.getModel().getAllowStop(target) && !QCPerm.QUESTCREATOR_ADMIN.has(sender)) {
									QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(sender, "{quest}", quest.getModel().getName(target));
									return;
								}
								// cancel
								quest.stop(admin ? StopCause.COMMAND : StopCause.COMMAND_ADMIN, false, false, true);
								QCLocale.MSG_QUESTCREATOR_STOPQUEST.send(sender, "{player}", target.getName(), "{quest}", model.getName(target));
								if (!self) QCLocale.MSG_QUESTCREATOR_STOPQUESTBY.send(target, "{player}", sender.getName(), "{quest}", model.getName(target));
							}
						}
					}
				}
			}.operate();
		}
	}

}
