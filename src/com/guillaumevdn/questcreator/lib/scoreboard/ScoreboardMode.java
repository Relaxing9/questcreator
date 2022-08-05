package com.guillaumevdn.questcreator.lib.scoreboard;

/**
 * @author GuillaumeVDN
 */
public enum ScoreboardMode {

	NONE(ScoreboardManagerNone.class),
	ONE_QUEST(ScoreboardManagerOneQuest.class),
	MULTIPLE_QUESTS(ScoreboardManagerMultipleQuests.class),
	MULTIPLE_QUESTS_SCROLLABLE(ScoreboardManagerMultipleQuestsScrollable.class);

	private Class<? extends ScoreboardManager> managerClass;

	ScoreboardMode(Class<? extends ScoreboardManager> managerClass) {
		this.managerClass = managerClass;
	}

	// ----- get
	public ScoreboardManager createManager() throws Throwable {
		return managerClass.newInstance();
	}

}
