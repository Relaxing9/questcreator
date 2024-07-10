package com.guillaumevdn.questcreator;

import com.guillaumevdn.gcore.lib.permission.Permission;
import com.guillaumevdn.gcore.lib.permission.PermissionContainer;

/**
 * @author GuillaumeVDN
 */
public class PermissionQC extends PermissionContainer {

	private static PermissionQC instance = null;

	public static PermissionQC inst() {
		return instance;
	}

	public PermissionQC() {
		super(QuestCreator.inst());
		instance = this;
	}

	// ----- admin
	public final Permission questcreatorAdmin = setAdmin("questcreator.admin");
	public final Permission questcreatorBypassHideChat = set("questcreator.bypasshidechat");

	// ----- quest
	public final Permission questcreatorQuestStop = set("questcreator.quest.stop");
	public final Permission questcreatorQuestLeave = set("questcreator.quest.leave");

	// ----- gui
	public final Permission questcreatorGuiStart = set("questcreator.gui.start");
	public final Permission questcreatorGuiStop = set("questcreator.gui.stop");

	// ----- command
	public final Permission questcreatorCommandDirectmenu = set("questcreator.command.directmenu");
	public final Permission questcreatorCommandSilent = set("questcreator.command.silent");

	public final Permission questcreatorCommandActionbar = set("questcreator.command.actionbar");
	public final Permission questcreatorCommandActionbarOthers = set("questcreator.command.actionbar.others");

	public final Permission questcreatorCommandBossbar = set("questcreator.command.bossbar");
	public final Permission questcreatorCommandBossbarOthers = set("questcreator.command.bossbar.others");

	public final Permission questcreatorCommandComplete = set("questcreator.command.complete");

	public final Permission questcreatorCommandCompletebranch = set("questcreator.command.completebranch");

	public final Permission questcreatorCommandCoop = set("questcreator.command.coop");
	public final Permission questcreatorCommandCoopLeave = set("questcreator.command.coop.leave");

	public final Permission questcreatorCommandEdit = set("questcreator.command.edit");

	public final Permission questcreatorCommandGoto = set("questcreator.command.goto");

	public final Permission questcreatorCommandGPS = set("questcreator.command.gps");
	public final Permission questcreatorCommandGPSOthers = set("questcreator.command.gps.others");

	public final Permission questcreatorCommandIncreaseProgress = set("questcreator.command.increaseprogress");

	public final Permission questcreatorCommandJournal = set("questcreator.command.journal");
	public final Permission questcreatorCommandJournalOpen = set("questcreator.command.journal.open");
	public final Permission questcreatorCommandJournalOthers = set("questcreator.command.journal.others");

	public final Permission questcreatorCommandList = set("questcreator.command.list");

	public final Permission questcreatorCommandLogspam = set("questcreator.command.logspam");

	public final Permission questcreatorCommandMenu = set("questcreator.command.menu");
	public final Permission questcreatorCommandMenuActive = set("questcreator.command.menu.active");
	public final Permission questcreatorCommandMenuOthers = set("questcreator.command.menu.others");

	public final Permission questcreatorCommandModelVariable = set("questcreator.command.modelvariable");

	public final Permission questcreatorCommandPerformglobalbranch = set("questcreator.command.performglobalbranch");

	public final Permission questcreatorCommandPerformglobalobject = set("questcreator.command.performglobalobject");

	public final Permission questcreatorCommandPoints = set("questcreator.command.points");
	public final Permission questcreatorCommandPointsOthers = set("questcreator.command.points.others");
	public final Permission questcreatorCommandPointsModify = set("questcreator.command.points.modify");

	public final Permission questcreatorCommandProgress = set("questcreator.command.progress");
	public final Permission questcreatorCommandProgressOthers = set("questcreator.command.progress.others");

	public final Permission questcreatorCommandQueue = set("questcreator.command.queue");
	public final Permission questcreatorCommandQueueLeave = set("questcreator.command.queue.leave");
	public final Permission questcreatorCommandQueueOthers = set("questcreator.command.queue.others");

	public final Permission questcreatorCommandReset = set("questcreator.command.reset");

	public final Permission questcreatorCommandResetpool = set("questcreator.command.resetpool");
	public final Permission questcreatorCommandResetpoolOthers = set("questcreator.command.resetpool.others");
	public final Permission questcreatorCommandResetpoolAll = set("questcreator.command.resetpool.all");

	public final Permission questcreatorCommandScoreboard = set("questcreator.command.scoreboard");
	public final Permission questcreatorCommandScoreboardOthers = set("questcreator.command.scoreboard.others");

	public final Permission questcreatorCommandServerVariable = set("questcreator.command.servervariable");

	public final Permission questcreatorCommandSetpooltokens = set("questcreator.command.setpooltokens");

	public final Permission questcreatorCommandStart = set("questcreator.command.start");
	public final Permission questcreatorCommandStartOthers = set("questcreator.command.start.others");
	public final Permission questcreatorCommandStartCoop = set("questcreator.command.start.coop");

	public final Permission questcreatorCommandState = set("questcreator.command.state");

	public final Permission questcreatorCommandStop = set("questcreator.command.stop");
	public final Permission questcreatorCommandStopOthers = set("questcreator.command.stop.others");
	public final Permission questcreatorCommandStopAll = set("questcreator.command.stop.all");

	public final Permission questcreatorCommandTitle = set("questcreator.command.title");
	public final Permission questcreatorCommandTitleOthers = set("questcreator.command.title.others");

	public final Permission questcreatorCommandUser = set("questcreator.command.user");

	public final Permission questcreatorCommandVariable = set("questcreator.command.variable");

}
