package com.guillaumevdn.questcreator;

import com.guillaumevdn.gcore.lib.Perm;

public class QCPerm {

	public static final Perm QUESTCREATOR_ROOT = new Perm(null, "questcreator.*");
	public static final Perm QUESTCREATOR_ADMIN = new Perm(QUESTCREATOR_ROOT, "questcreator.admin");

	public static final Perm QUESTCREATOR_GUI_ROOT = new Perm(QUESTCREATOR_ROOT, "questcreator.gui.*");
	public static final Perm QUESTCREATOR_GUI_START = new Perm(QUESTCREATOR_GUI_ROOT, "questcreator.gui.start");
	public static final Perm QUESTCREATOR_GUI_STOP = new Perm(QUESTCREATOR_GUI_ROOT, "questcreator.gui.stop");
	public static final Perm QUESTCREATOR_GUI_QUITCOOP = new Perm(QUESTCREATOR_GUI_ROOT, "questcreator.gui.quitcoop");
	public static final Perm QUESTCREATOR_GUI_SEE_ROOT = new Perm(QUESTCREATOR_GUI_ROOT, "questcreator.gui.see.*");
	public static final Perm QUESTCREATOR_GUI_SEE_AVAILABLE = new Perm(QUESTCREATOR_GUI_SEE_ROOT, "questcreator.gui.see.available");
	public static final Perm QUESTCREATOR_GUI_SEE_PROGRESS = new Perm(QUESTCREATOR_GUI_SEE_ROOT, "questcreator.gui.see.progress");
	public static final Perm QUESTCREATOR_GUI_SEE_COOLDOWN = new Perm(QUESTCREATOR_GUI_SEE_ROOT, "questcreator.gui.see.cooldown");
	public static final Perm QUESTCREATOR_GUI_SEE_COMPLETED = new Perm(QUESTCREATOR_GUI_SEE_ROOT, "questcreator.gui.see.completed");
	public static final Perm QUESTCREATOR_GUI_SEE_UNAVAILABLE = new Perm(QUESTCREATOR_GUI_SEE_ROOT, "questcreator.gui.see.unavailable");

	// commands
	public static final Perm QUESTCREATOR_COMMAND_ROOT = new Perm(QUESTCREATOR_ROOT, "questcreator.command.*");

	public static final Perm QUESTCREATOR_COMMAND_EDIT = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.edit");
	public static final Perm QUESTCREATOR_COMMAND_LIST = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.list");
	public static final Perm QUESTCREATOR_COMMAND_SILENT = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.silent");

	public static final Perm QUESTCREATOR_COMMAND_QUEUE = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.queue");
	public static final Perm QUESTCREATOR_COMMAND_QUEUE_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.queue.others");

	public static final Perm QUESTCREATOR_COMMAND_STOP = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.stop");
	public static final Perm QUESTCREATOR_COMMAND_STOP_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.stop.others");
	public static final Perm QUESTCREATOR_COMMAND_STOP_ALL = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.stop.all");

	public static final Perm QUESTCREATOR_COMMAND_RESET = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.reset");
	public static final Perm QUESTCREATOR_COMMAND_RESET_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.reset.others");
	public static final Perm QUESTCREATOR_COMMAND_RESET_ALL = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.reset.all");

	public static final Perm QUESTCREATOR_COMMAND_RESETPOOL = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.resetpool");
	public static final Perm QUESTCREATOR_COMMAND_RESETPOOL_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.resetpool.others");
	public static final Perm QUESTCREATOR_COMMAND_RESETPOOL_ALL = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.resetpool.all");

	public static final Perm QUESTCREATOR_COMMAND_SETCOMPLETED = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.setcompleted");
	public static final Perm QUESTCREATOR_COMMAND_SETCOMPLETED_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.setcompleted.others");

	public static final Perm QUESTCREATOR_COMMAND_QUEST_GOTO = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.goto");
	public static final Perm QUESTCREATOR_COMMAND_QUEST_GOTO_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.goto.others");

	public static final Perm QUESTCREATOR_COMMAND_PROGRESS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.progress");
	public static final Perm QUESTCREATOR_COMMAND_PROGRESS_ADMIN = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.progress.admin");
	public static final Perm QUESTCREATOR_COMMAND_PROGRESS_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.progress.others");

	public static final Perm QUESTCREATOR_COMMAND_JOURNAL = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.journal");
	public static final Perm QUESTCREATOR_COMMAND_JOURNAL_RESET = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.journal.reset");
	public static final Perm QUESTCREATOR_COMMAND_JOURNAL_RESET_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.journal.others");

	public static final Perm QUESTCREATOR_COMMAND_SCOREBOARD = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.scoreboard");
	public static final Perm QUESTCREATOR_COMMAND_SCOREBOARD_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.scoreboard.others");

	public static final Perm QUESTCREATOR_COMMAND_ACTIONBAR = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.actionbar");
	public static final Perm QUESTCREATOR_COMMAND_ACTIONBAR_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.actionbar.others");

	public static final Perm QUESTCREATOR_COMMAND_BOSSBAR = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.bossbar");
	public static final Perm QUESTCREATOR_COMMAND_BOSSBAR_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.bossbar.others");

	public static final Perm QUESTCREATOR_COMMAND_MENU = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.menu");
	public static final Perm QUESTCREATOR_COMMAND_MENU_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.menu.others");
	public static final Perm QUESTCREATOR_COMMAND_MENU_SPECIFIC = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.menu.specific");

	public static final Perm QUESTCREATOR_COMMAND_RANKING = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.ranking");
	public static final Perm QUESTCREATOR_COMMAND_RANKING_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.ranking.others");
	public static final Perm QUESTCREATOR_COMMAND_RANKING_SPECIFIC = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.ranking.specific");

	public static final Perm QUESTCREATOR_COMMAND_STATS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.stats");
	public static final Perm QUESTCREATOR_COMMAND_STATS_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.stats.others");

	public static final Perm QUESTCREATOR_COMMAND_START = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.start");
	public static final Perm QUESTCREATOR_COMMAND_START_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.start.others");
	public static final Perm QUESTCREATOR_COMMAND_START_ONLINE = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.start.online");

	public static final Perm QUESTCREATOR_COMMAND_INVITE = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.invite");

	public static final Perm QUESTCREATOR_COMMAND_VARIABLES_OTHERS = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.variables.others");
	public static final Perm QUESTCREATOR_COMMAND_VARIABLES_SEE = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.variables.see");
	public static final Perm QUESTCREATOR_COMMAND_VARIABLES_SET = new Perm(QUESTCREATOR_COMMAND_ROOT, "questcreator.command.variables.set");

	// editor
	// TODO : what do we do with that
	public static final Perm QUESTCREATOR_EDITOR_ROOT = new Perm(QUESTCREATOR_ROOT, "questcreator.editor.*");

	public static final Perm QUESTCREATOR_EDITOR_MODEL_CREATE = new Perm(QUESTCREATOR_ROOT, "questcreator.editor.model.create");
	public static final Perm QUESTCREATOR_EDITOR_MODEL_EDIT = new Perm(QUESTCREATOR_ROOT, "questcreator.editor.model.edit");
	public static final Perm QUESTCREATOR_EDITOR_MODEL_DELETE = new Perm(QUESTCREATOR_ROOT, "questcreator.editor.model.delete");

	public static final Perm QUESTCREATOR_EDITOR_BRANCH_CREATE = new Perm(QUESTCREATOR_ROOT, "questcreator.editor.branch.create");
	public static final Perm QUESTCREATOR_EDITOR_BRANCH_EDIT = new Perm(QUESTCREATOR_ROOT, "questcreator.editor.branch.edit");
	public static final Perm QUESTCREATOR_EDITOR_BRANCH_DELETE = new Perm(QUESTCREATOR_ROOT, "questcreator.editor.branch.delete");

	public static final Perm QUESTCREATOR_EDITOR_OBJECT_CREATE = new Perm(QUESTCREATOR_ROOT, "questcreator.editor.object.create");
	public static final Perm QUESTCREATOR_EDITOR_OBJECT_EDIT = new Perm(QUESTCREATOR_ROOT, "questcreator.editor.object.edit");
	public static final Perm QUESTCREATOR_EDITOR_OBJECT_DELETE = new Perm(QUESTCREATOR_ROOT, "questcreator.editor.object.delete");

	public static final Perm QUESTCREATOR_EDITOR_CONDITION_DELETE = new Perm(QUESTCREATOR_ROOT, "questcreator.editor.condition.delete");

}
