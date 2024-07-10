package com.guillaumevdn.questcreator.lib.logging;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.ZonedDateTime;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import com.guillaumevdn.gcore.lib.logging.Logger;
import com.guillaumevdn.gcore.lib.object.Params;
import com.guillaumevdn.gcore.lib.string.StringUtils;
import com.guillaumevdn.questcreator.ConfigQC;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.WorkerQC;
import com.guillaumevdn.questcreator.integration.bungeecord.BungeeHandler;
import com.guillaumevdn.questcreator.lib.branch.Branch;
import com.guillaumevdn.questcreator.lib.functional.ElementFunctionalModel;
import com.guillaumevdn.questcreator.lib.functional.FunctionalQuest;
import com.guillaumevdn.questcreator.lib.goto_.Goto;
import com.guillaumevdn.questcreator.lib.model.AbstractElementModel;
import com.guillaumevdn.questcreator.lib.object.element.AbstractElementQuestObject;
import com.guillaumevdn.questcreator.lib.pool.ElementPool;
import com.guillaumevdn.questcreator.lib.quest.AbstractQuest;
import com.guillaumevdn.questcreator.lib.quest.QuestEndType;

/**
 * @author GuillaumeVDN
 */
public final class LogUtils {

	public static void log(LogType type, Object... parameters) {
		if (!QuestCreator.inst().getQuestsLogger().isLogConsole() && !QuestCreator.inst().getQuestsLogger().isLogFile() && !ConfigQC.individualPlayerLogger
				&& !ConfigQC.individualQuestLogger) {
			return;
		}
		Params params = Params.of(parameters);
		String line = "";

		// detect if is from bungeecord
		StringWriter writer = new StringWriter();
		new Error().printStackTrace(new PrintWriter(writer));
		if (writer.toString().contains(BungeeHandler.class.getSimpleName())) {
			line += "[FROM BUNGEE] ";
		}

		// find player
		OfflinePlayer p = params.getOrDefault(OfflinePlayer.class, null);
		if (p == null) {
			UUID playerUUID = params.getOrDefault(UUID.class, null);
			if (playerUUID != null)
				p = Bukkit.getOfflinePlayer(playerUUID);
		}
		AbstractQuest quest = params.getOrDefault(AbstractQuest.class, null);
		if (p == null && quest != null) {
			p = quest.getOnlineLeader();
		}
		final OfflinePlayer player = p; // pepega eclipse
		Throwable trace = params.getOrDefault(Throwable.class, null);
		line += player == null ? "-" : player.getName();

		// quest
		if (quest != null) {
			line += " | quest " + Bukkit.getOfflinePlayer(quest.getLeader()).getName() + "/" + quest.getModelId()
					+ (quest instanceof FunctionalQuest ? " (functional)" : "");
			Branch branch = params.getOrDefault(Branch.class, null);
			QuestEndType endType = params.getOrDefault(QuestEndType.class, null);
			AbstractElementQuestObject object = params.getOrDefault(AbstractElementQuestObject.class, null);
			if (branch != null) {
				line += "/" + branch.getBranchId();
			}
			if (object != null) {
				if (endType != null) {
					line += "/end objects " + endType.name().toLowerCase();
				}
				line += "/" + object.getId();
			}
		}
		// model
		else {
			AbstractElementModel model = params.getOrDefault(AbstractElementModel.class, null);
			if (model != null) {
				line += " | quest " + model.getId() + (model instanceof ElementFunctionalModel ? " (functional)" : "");
			}
		}

		// quest pool
		ElementPool pool = params.getOrDefault(ElementPool.class, null);
		if (pool != null) {
			line += " | pool " + pool.getId();
		}

		// goto
		Goto goto_ = params.getOrDefault(Goto.class, null);
		if (goto_ != null) {
			line += " | goto " + goto_.getType() + (!goto_.getArguments().isEmpty() ? " " + StringUtils.toTextString(" ", goto_.getArguments()) : "");
		}

		// message
		line += " | " + type.buildMessage(params);

		// log in individual players logger
		if (ConfigQC.individualPlayerLogger) {
			if (player != null && (quest == null || player.getUniqueId().equals(quest.getLeader()) || ConfigQC.logCoopInIndividualPlayerLogger)) {
				getPlayerLogger(player.getUniqueId()).log(type.getLevel(), line, false, trace);
			}
			if (quest != null && ConfigQC.logCoopInIndividualPlayerLogger) {
				final String lineF = line; // fbfDebilus
				quest.getOnlinePlayers().stream().filter(pl -> player == null || !player.equals(pl))
						.forEach(pl -> getPlayerLogger(pl.getUniqueId()).log(type.getLevel(), lineF, false, trace));
			}
		}

		// log in quest logger
		if (ConfigQC.individualQuestLogger && quest != null) {
			getQuestLogger(quest).log(type.getLevel(), line, false, trace);
		}

		// log in global quests logger
		QuestCreator.inst().getQuestsLogger().log(type.getLevel(), line, false, trace);
	}

	private static Logger getPlayerLogger(UUID player) {
		String id = "player_" + player;
		Logger logger = QuestCreator.inst().getLogger(id);
		if (logger == null) {
			QuestCreator.inst().registerLogger(logger = new Logger(QuestCreator.inst(), id, false, true) {

				@Override
				public boolean isLogConsole() {
					return super.isLogConsole() || WorkerQC.inst().isLogSpam(Bukkit.getPlayer(player));
				}

				@Override
				public File getFile() {
					return new File(QuestCreator.inst().getDataFolder() + "/logs/players/" + id.substring("player_".length()) + ".log");
				}

				@Override
				public File getArchiveFile(ZonedDateTime date) {
					return new File(QuestCreator.inst().getDataFolder() + "/logs/archived/players/" + id.substring("player_".length()) + "-"
							+ date.format(LOCALDATETIME_FORMAT) + ".log");
				}

			});
		}
		return logger;
	}

	private static Logger getQuestLogger(AbstractQuest quest) {
		String id = (quest instanceof FunctionalQuest ? "functional_" : "") + "quest_" + quest.getModelId() + "_"
				+ Bukkit.getOfflinePlayer(quest.getLeader()).getName() + "_" + quest.getUniqueId();
		Logger logger = QuestCreator.inst().getLogger(id);
		if (logger == null) {
			QuestCreator.inst().registerLogger(logger = new Logger(QuestCreator.inst(), id, false, true) {

				@Override
				public File getFile() {
					return new File(QuestCreator.inst().getDataFolder() + "/logs/quests/" + id.substring("quest_".length()) + ".log");
				}

				@Override
				public File getArchiveFile(ZonedDateTime date) {
					return new File(QuestCreator.inst().getDataFolder() + "/logs/archived/quests/" + id.substring("quest_".length()) + "-"
							+ date.format(LOCALDATETIME_FORMAT) + ".log");
				}

			});
		}
		return logger;
	}

}
