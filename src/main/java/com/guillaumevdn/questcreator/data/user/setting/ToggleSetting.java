package com.guillaumevdn.questcreator.data.user.setting;

import java.util.function.BiConsumer;
import java.util.function.Predicate;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.data.user.UserQC;
import com.guillaumevdn.questcreator.integration.gps.IntegrationInstanceGPS;
import com.guillaumevdn.questcreator.lib.journal.JournalUtils;
import com.guillaumevdn.questcreator.lib.quest.QuestUtilsFlow;

/**
 * @author GuillaumeVDN
 */
public enum ToggleSetting {

	JOURNAL(UserQC::isJournalToggle, (user, player) -> {
		user.setJournalToggle(!user.isJournalToggle());
		if (player != null) {
			if (user.isJournalToggle()) {
				JournalUtils.attemptGive(player);
			} else {
				JournalUtils.remove(player);
			}
		}
	}), GPS(UserQC::isGPSToggle, (user, player) -> {
		user.setGPSToggle(!user.isGPSToggle());
		if (player != null) {
			if (!user.isGPSToggle()) {
				IntegrationInstanceGPS gps = (IntegrationInstanceGPS) QuestCreator.inst().getIntegration("GPS").getInstance();
				gps.stopGPS(player);
			}
		}
	}), ACTIONBAR(UserQC::isActionbarToggle, (user, player) -> {
		user.setActionbarToggle(!user.isActionbarToggle());
		if (player != null) {
			QuestUtilsFlow.stopLastProgressActionbar(player); // stop it even if it's toggled on because otherwise it wouldn't show up instantly (if he spams
																// the command or so)
			if (user.isActionbarToggle()) {
				QuestUtilsFlow.sendActionbarLoop(player, null);
			}
		}
	}), BOSSBAR(UserQC::isBossbarToggle, (user, player) -> {
		user.setBossbarToggle(!user.isBossbarToggle());
		if (player != null) {
			QuestUtilsFlow.stopLastProgressBossbar(player); // stop it even if it's toggled on because otherwise it wouldn't show up instantly (if he spams the
															// command or so)
			if (user.isBossbarToggle()) {
				QuestUtilsFlow.sendBossbarLoop(player, null);
			}
		}
	}), TITLE(UserQC::isTitleToggle, (user, player) -> {
		user.setTitleToggle(!user.isTitleToggle());
		if (player != null) {
			QuestUtilsFlow.stopLastProgressTitle(player); // stop it even if it's toggled on because otherwise it wouldn't show up instantly (if he spams the
															// command or so)
			if (user.isTitleToggle()) {
				QuestUtilsFlow.sendTitleLoop(player, null);
			}
		}
	}), SCOREBOARD(UserQC::isScoreboardToggle, (user, player) -> {
		user.setScoreboardToggle(!user.isScoreboardToggle());
		if (player != null) {
			if (user.isScoreboardToggle()) {
				WorkerQC.inst().getScoreboardManager().start(player);
			} else {
				WorkerQC.inst().getScoreboardManager().stop(player);
			}
		}
	}),;

	private Predicate<UserQC> isToggled;
	private BiConsumer<UserQC, Player> toggler;

	private ToggleSetting(Predicate<UserQC> isToggled, BiConsumer<UserQC, Player> toggler) {
		this.isToggled = isToggled;
		this.toggler = toggler;
	}

	// ----- do
	public boolean isToggled(UserQC user) {
		return isToggled.test(user);
	}

	public void toggle(UserQC user) {
		toggler.accept(user, Bukkit.getPlayer(user.getUniqueId()));
	}

}
