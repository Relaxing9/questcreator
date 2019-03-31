package be.pyrrh4.questcreator.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.command.CommandArgument;
import be.pyrrh4.pyrcore.lib.command.CommandCall;
import be.pyrrh4.pyrcore.lib.command.Param;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QCPerm;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.StopCause;
import be.pyrrh4.questcreator.module.gui.ActiveQuestSelectorGUI;
import be.pyrrh4.questcreator.module.model.Model;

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

	// FIXME v5 : all commands can be used on offline players
	@Override
	protected void perform(CommandCall call) {
		final CommandSender sender = call.getSender();
		// stop all
		if (paramAll.has(call)) {
			if (!paramAll.ensureAuthorization(call)) {
				return;
			}
			final Player target = paramPlayer.getPlayer(call, true);
			if (target != null) {
				final boolean self = sender.getName().equalsIgnoreCase(target.getName());
				final boolean admin = paramPlayer.has(call);
				// no quests
				if (QuestCreator.inst().getData().getQuests().getElements(new UserInfo(target)).isEmpty()) {
					QCLocale.MSG_QUESTCREATOR_NOACTIVEQUEST.send(sender, "{player}", target.getName());
					return;
				}
				// stop all
				else {
					for (Quest quest : QuestCreator.inst().getData().getQuests().getElements(new UserInfo(target))) {
						// can't stop
						if (!admin && !quest.getModel().getAllowStop(target) && !QCPerm.QUESTCREATOR_ADMIN.has(sender)) {
							QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(sender, "{quest}", quest.getModel().getName(target));
							continue;
						}
						// stop
						quest.stop(admin ? StopCause.COMMAND : StopCause.COMMAND_ADMIN, false, false, true);
						QCLocale.MSG_QUESTCREATOR_STOPQUEST.send(sender, "{player}", target.getName(), "{quest}", quest.getModel().getName(target));
						if (!self) QCLocale.MSG_QUESTCREATOR_STOPQUESTBY.send(target, "{player}", sender.getName(), "{quest}", quest.getModel().getName(target));
					}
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
				if (paramQuest.has(call)) {
					Model model = paramQuest.get(call, QuestCreator.MODEL_PARSER);
					if (model != null) {
						// not active quest
						Quest quest = QuestCreator.inst().getData().getQuests().getElement(new UserInfo(target), model.getId());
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
				// must select a quest in the GUI
				else {
					// no quests
					if (QuestCreator.inst().getData().getQuests().getElements(new UserInfo(target)).isEmpty()) {
						QCLocale.MSG_QUESTCREATOR_NOACTIVEQUEST.send(sender, "{player}", target.getName());
						return;
					}
					// open quest selector
					else {
						// if is console, send param error message
						if (!call.senderIsPlayer()) {
							paramQuest.getString(call);
							return;
						}
						// open GUI
						new ActiveQuestSelectorGUI(target, QCLocale.GUI_QUESTCREATOR_STOPSELECTNAME.getLine("{player}", target.getName())) {
							@Override
							public void onSelect(Quest quest) {
								// can't stop
								if (!admin && !quest.getModel().getAllowStop(target) && !QCPerm.QUESTCREATOR_ADMIN.has(sender)) {
									QCLocale.MSG_QUESTCREATOR_CANTSTOPQUEST.send(sender, "{quest}", quest.getModel().getName(target));
									return;
								}
								// stop
								quest.stop(admin ? StopCause.COMMAND : StopCause.COMMAND_ADMIN, false, false, true);
								QCLocale.MSG_QUESTCREATOR_STOPQUEST.send(sender, "{player}", target.getName(), "{quest}", quest.getModel().getName(target));
								if (!self) QCLocale.MSG_QUESTCREATOR_STOPQUESTBY.send(target, "{player}", sender.getName(), "{quest}", quest.getModel().getName(target));
							}
						}.open(call.getSenderAsPlayer());
					}
				}
			}
		}
	}

}
