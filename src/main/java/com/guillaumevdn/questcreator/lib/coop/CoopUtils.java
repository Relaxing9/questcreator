package com.guillaumevdn.questcreator.lib.coop;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.questcreator.TextQC;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.lib.model.ElementModel;
import com.guillaumevdn.questcreator.lib.quest.PreconditionsContext;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlowStart;

/**
 * @author GuillaumeVDN
 */
public final class CoopUtils {

	public static void attemptToJoinCoop(Coop coop, Player player, boolean skipInvite) {
		// coop is full
		if (coop.getParty().getCoop().size() + 1 >= coop.getModel().getMaxPlayers().parse(coop).orElse(1)) {
			TextQC.messageCoopFull.replace("{leader}", () -> coop.getParty().getLeader().getName()).send(player);
			return;
		}
		// not invited
		if (!skipInvite && !coop.getInvited().remove(player.getUniqueId())) {
			TextQC.messageCoopNotInvited.replace("{leader}", () -> coop.getParty().getLeader().getName()).send(player);
			TextQC.messageCoopNotInvitedLeader.replace("{player}", () -> player.getName()).send(coop.getParty().getLeader());
			return;
		}
		// add in coop if not there already
		List<Player> others = coop.getParty().getAllPlayers();
		if (coop.getParty().addCoopPlayer(player)) {
			TextQC.messageCoopJoin.replace("{quest}", () -> coop.getModel().getDisplayName().parse(coop))
					.replace("{leader}", () -> coop.getParty().getLeader().getName()).replace("{current}", () -> coop.getParty().getCoop().size() + 1)
					.replace("{max}", () -> coop.getModel().getMaxPlayers().parse(coop).orElse(1)).send(player);
			TextQC.messageCoopJoinOthers.replace("{quest}", () -> coop.getModel().getDisplayName().parse(coop)).replace("{player}", () -> player.getName())
					.replace("{current}", () -> coop.getParty().getCoop().size() + 1)
					.replace("{max}", () -> coop.getModel().getMaxPlayers().parse(coop).orElse(1)).send(others);
			coop.getGuiLeader().refill();
			coop.getGuiCoop().refill();
		}
		// reopen GUI anyway
		if (player.isOnline()) {
			coop.getGuiCoop().openFor(player.getPlayer(), null);
		}
	}

	public static void attemptToLeaveCoop(Coop coop, Player player, ElementModel becauseStartingQuest) {
		// remove from coop if there
		if (coop.getParty().removeCoopPlayer(player)) {
			if (!coop.getModel().equals(becauseStartingQuest)) {
				TextQC.messageCoopLeave.replace("{leader}", () -> coop.getParty().getLeader().getName()).send(player);
				TextQC.messageCoopLeaveOthers.replace("{player}", () -> player.getName()).replace("{current}", () -> coop.getParty().getCoop().size() + 1)
						.replace("{max}", () -> coop.getModel().getMaxPlayers().parse(coop).orElse(1)).send(coop.getParty().getAllPlayers());
			}
			coop.getGuiLeader().refill();
			coop.getGuiCoop().refill();
			// close GUI
			if (player.isOnline()) {
				player.getPlayer().closeInventory();
			}
		}
	}

	public static void attemptToKickCoop(Coop coop, Player player) {
		// remove from coop if there
		if (coop.getParty().removeCoopPlayer(player)) {
			TextQC.messageCoopKick.replace("{leader}", () -> coop.getParty().getLeader().getName()).send(player);
			TextQC.messageCoopKickOthers.replace("{player}", () -> player.getName()).replace("{current}", () -> coop.getParty().getCoop().size() + 1)
					.replace("{max}", () -> coop.getModel().getMaxPlayers().parse(coop).orElse(1)).send(player);
			coop.getGuiLeader().refill();
			coop.getGuiCoop().refill();
			if (player.isOnline()) {
				player.getPlayer().closeInventory();
			}
		}
		// remove from invites if there
		else if (coop.getInvited().remove(player.getUniqueId())) {
			TextQC.messageCoopKickInviteLeader.replace("{player}", () -> player.getName()).send(coop.getParty().getLeader());
		}
		// not there at all
		else {
			TextQC.messageCoopKickNotInLeader.replace("{player}", () -> player.getName()).send(coop.getParty().getLeader());
		}
	}

	public static void attemptToStart(Coop coop) {
		QuestUtilsFlowStart.attemptStartOrNotifyErrors(coop.getModel(), coop.getParty(), PreconditionsContext.CHECK_IF_CAN_START_OR_QUEUE,
				coop.getStartCause());
	}

	public static void quitCoop(Party party, ElementModel becauseStartingQuest) {
		party.getAllPlayers().forEach(player -> quitCoop(player, becauseStartingQuest));
	}

	public static void quitCoop(Player player, ElementModel becauseStartingQuest) {
		Coop coop = WorkerQC.inst().getCoop(player);
		if (coop == null) {
			return;
		}
		// disband if leader
		if (coop.getParty().getLeader().equals(player)) {
			if (!coop.getModel().equals(becauseStartingQuest)) {
				TextQC.messageCoopDisband.replace("{quest}", () -> coop.getModel().getDisplayName().parse(coop)).send(player);
				coop.getParty().getCoop().forEach(pl -> TextQC.messageCoopDisbandOthers.replace("{quest}", () -> coop.getModel().getDisplayName().parse(coop))
						.replace("{leader}", () -> player.getName()).send(pl));
			}
			WorkerQC.inst().unregisterCoop(coop);
		}
		// regular leave
		else {
			attemptToLeaveCoop(coop, player, becauseStartingQuest);
		}
	}

}
