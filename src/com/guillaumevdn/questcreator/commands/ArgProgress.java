package com.guillaumevdn.questcreator.commands;

import java.text.DateFormat;
import java.util.Date;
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
import com.guillaumevdn.questcreator.module.model.Model;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.FollowedObjectData;
import com.guillaumevdn.questcreator.util.QCUtils;
import com.guillaumevdn.questcreator.util.QuestOperator;

public class ArgProgress extends CommandArgument {

	private static final Param paramAdmin = new Param(Utils.asList("admin"), null, QCPerm.QUESTCREATOR_COMMAND_PROGRESS_ADMIN, false, false);
	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), "id", null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), "name", QCPerm.QUESTCREATOR_COMMAND_PROGRESS_OTHERS, false, false);

	public ArgProgress() {
		super(QuestCreator.inst(), Utils.asList("progress", "objective", "goal", "check"), "see the quests progression", QCPerm.QUESTCREATOR_COMMAND_PROGRESS, false,
				paramAdmin, paramQuest, paramPlayer);
	}

	@Override
	public void perform(final CommandCall call) {
		// var
		final CommandSender sender = call.getSender();
		final OfflinePlayer target = paramPlayer.getOfflinePlayer(call, true);
		if (target != null) {
			// get quests
			final UserInfo info = new UserInfo(target);
			new QuestOperator(info) {
				@Override
				protected void process(QCUser user, List<Quest> quests) {
					boolean admin = paramAdmin.has(call);
					// specified model
					if (paramQuest.has(call)) {
						Model model = paramQuest.get(call, QuestCreator.MODEL_PARSER);
						if (model != null) {
							// not active quest
							Quest quest = QCUtils.getActiveQuest(quests, model.getId());
							if (quest == null) {
								QCLocale.MSG_QUESTCREATOR_NOTACTIVEQUEST.send(sender, "{player}", target.getName(), "{quest}", model.getName(target.isOnline() ? target.getPlayer() : null));
								return;
							}
							// show tree
							showTree(sender, quest, admin);
						}
					}
					// all quests
					else {
						// no quests
						if (quests.isEmpty()) {
							QCLocale.MSG_QUESTCREATOR_NOACTIVEQUEST.send(call.getSender(), "{player}", target.getName());
							return;
						}
						// show all
						else {
							for (Quest quest : quests) {
								showTree(sender, quest, admin);
							}
						}
					}
				}
			}.operate();
		}
	}

	private void showTree(CommandSender sender, Quest quest, boolean admin) {
		// header
		Player leader = quest.getLeader().toPlayer();
		(admin ? QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_HEADERADMIN : QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_HEADER).send(sender, "{quest}", quest.getModel().getName(leader), "{quest_id}", quest.getModel().getId());
		// settings
		(admin ? QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_STARTEDADMIN : QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_STARTED).send(sender, "{date}", DateFormat.getInstance().format(new Date(quest.getStarted())), "{reason}", quest.getStartCause().toString());
		QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_LASTACTION.send(sender, "{date}", DateFormat.getInstance().format(new Date(quest.getLastUpdate())));
		// leader
		QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_LEADER.send(sender, "{leader}", getPlayerText(quest.getLeader()));
		// players
		List<String> coop = Utils.emptyList();
		for (UserInfo coopUser : quest.getCoopUsers()) {
			coop.add(getPlayerText(coopUser));
		}
		if (!coop.isEmpty()) {
			List<String> text = Utils.separateSentence(Utils.asNiceString(coop, true), 45, "§b ");
			QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_PLAYERS.send(sender, "{players}", text.get(0));
			for (int i = 1; i < text.size(); i++) {
				sender.sendMessage(text.get(i));
			}
		}
		// followed path
		if (admin) {
			List<String> path = Utils.emptyList();
			for (FollowedObjectData followed : quest.getFollowedPath()) {
				path.add(followed.getBranchId() + "." + followed.getObjectId());
			}
			if (!path.isEmpty()) {
				List<String> text = Utils.separateSentence(Utils.asNiceString(path, true), 45, "§b ");
				QCLocale.MISC_QUESTCREATOR_QUESTDETAIL_FOLLOWEDPATH.send(sender, "{followed_path}", text.get(0));
				for (int i = 1; i < text.size(); i++) {
					sender.sendMessage(text.get(i));
				}
			}
		}
		// detailed progress
		sender.sendMessage("");
		for (String txt : quest.getDetailedProgression(false, admin)) {
			sender.sendMessage(txt);
		}
		// footer
		QCLocale.MISC_QUESTCREATOR_QUESTDETAILFOOTER.send(sender);
	}

	private String getPlayerText(UserInfo user) {
		OfflinePlayer pl = user.toOfflinePlayer();
		return "§b" + pl.getName() + (pl.isOnline() ? " §a(●)" : " §c(⨯)") + "§7";
	}

}
