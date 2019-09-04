package com.guillaumevdn.questcreator.commands;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.GLocale;
import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.command.CommandArgument;
import com.guillaumevdn.gcore.lib.command.CommandCall;
import com.guillaumevdn.gcore.lib.command.Param;
import com.guillaumevdn.gcore.lib.util.Utils;
import com.guillaumevdn.questcreator.QCLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.api.QuestDivergeEvent;
import com.guillaumevdn.questcreator.module.QuestUserRole;
import com.guillaumevdn.questcreator.module.object.Divergence;
import com.guillaumevdn.questcreator.module.object.QObject;
import com.guillaumevdn.questcreator.module.object.type.ObjectDiverge;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.module.quest.QuestAwaiting;
import com.guillaumevdn.questcreator.util.DescUtils;
import com.guillaumevdn.questcreator.util.DescUtils.DescType;

public class ArgSystem extends CommandArgument {

	private static final Param paramAction = new Param(Utils.asList("action", "a"), null, null, false, false);
	private static final Param paramPlayer = new Param(Utils.asList("player", "p"), null, null, false, false);
	private static final Param paramQuest = new Param(Utils.asList("quest", "q"), null, null, false, false);
	private static final Param paramBranch = new Param(Utils.asList("branch", "b"), null, null, false, false);
	private static final Param paramObject = new Param(Utils.asList("object", "o"), null, null, false, false);
	private static final Param paramChoice = new Param(Utils.asList("divergence", "d"), null, null, false, false);
	private static final Param paramLeader = new Param(Utils.asList("leader", "l"), null, null, false, false);
	private static final Param paramWikitype = new Param(Utils.asList("wikitype", "wt"), null, null, false, false);
	private static final Param paramFakecraft = new Param(Utils.asList("fakecraft", "fc"), null, null, false, false);

	public ArgSystem() {
		super(QuestCreator.inst(), Utils.asList("system"), null, null, false, paramAction, paramPlayer, paramQuest, paramBranch, paramObject, paramChoice, paramLeader, paramWikitype, paramFakecraft);
	}

	@Override
	public void perform(CommandCall call) {
		String action = paramAction.getString(call);
		if (action != null) {
			Player player = paramPlayer.has(call) ? paramPlayer.getPlayer(call, false) : null;
			// diverge (here "player" is the guy who chooses)
			if (action.equalsIgnoreCase("diverge")) {
				// get ids
				UserInfo user = new UserInfo(player);
				Quest quest = QuestCreator.inst().getData().getQuests().getElement(user, paramQuest.getString(call));
				String branchId = paramBranch.getString(call);
				String objectId = paramObject.getString(call);
				String divergenceId = paramChoice.getString(call);
				if (player != null && quest != null && branchId != null && objectId != null && divergenceId != null) {
					// only the leader can choose
					if (quest.hasRole(user, QuestUserRole.LEADER)) {
						// get active branch
						ActiveBranch branch = quest.getCurrentBranch(branchId);
						if (branch != null) {
							// get valid object
							QObject object = quest.getValidBranchObject(branchId, objectId);
							if (Utils.instanceOf(object, ObjectDiverge.class)) {
								// get valid object
								ObjectProgression progress = branch.getActiveObject().getObjectProgression().get(objectId);
								if (progress != null && !progress.isComplete()) {
									// get divergence
									ObjectDiverge objectChoice = (ObjectDiverge) object;
									Divergence divergence = objectChoice.getChoices().getElement(divergenceId);
									if (divergence != null) {
										Bukkit.getPluginManager().callEvent(new QuestDivergeEvent(quest, objectChoice, divergence, player));
										return;
									}
								}
							}
						}
					}
				}
			}
			// coop action (here "player" is the guy who accepts)
			else if (action.equalsIgnoreCase("coopAccept")) {
				Player leader = paramLeader.getPlayer(call, false);
				QuestAwaiting awaiting = QuestCreator.inst().getQuestManager().getAwaitingQuestWhereLeader(leader);
				if (awaiting != null) {
					Integer max = awaiting.getModel().getMaxPlayers(leader);
					if (max > 0 && awaiting.getPlayersCount() >= max) {
						QCLocale.MSG_QUESTCREATOR_COOPQUESTFULL.send(player, "{quest}", awaiting.getModel().getName(leader));
						return;
					}
					if (awaiting.isPlayer(player)) {
						QCLocale.MSG_QUESTCREATOR_COOPQUESTALREADYSELF.send(player, "{quest}", awaiting.getModel().getName(leader));
						return;
					}
					QuestAwaiting currentAwaiting = QuestCreator.inst().getQuestManager().getAwaitingQuest(player);
					if (currentAwaiting != null) {
						currentAwaiting.leave(player);
					}
					awaiting.join(player);
					return;
				}
			}
			// gen wiki action
			else if (action.equalsIgnoreCase("genwiki")) {
				if (paramWikitype.has(call)) {
					DescType type = Utils.valueOfOrNull(DescType.class, paramWikitype.getString(call));
					if (type != null) {
						DescUtils.describe(type, true, call.getSender());
					}
				}
			}
			// unknown action
			GLocale.MSG_GENERIC_INVALIDACTION.send(player == null || player.equals(call.getSender()) ? call.getSender() : Utils.asList(call.getSender(), player), "{plugin}", QuestCreator.inst().getName(), "{action}", action);
		}
	}

}
