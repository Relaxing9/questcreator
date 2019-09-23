package com.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import com.guillaumevdn.gcore.data.UserInfo;
import com.guillaumevdn.gcore.lib.data.DataManager.Callback;
import com.guillaumevdn.gcore.lib.material.Mat;
import com.guillaumevdn.gcore.lib.parseable.Parseable;
import com.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import com.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import com.guillaumevdn.questcreator.QCEditorLocale;
import com.guillaumevdn.questcreator.QuestCreator;
import com.guillaumevdn.questcreator.data.QCUser;
import com.guillaumevdn.questcreator.module.BranchProgressAttemptResult;
import com.guillaumevdn.questcreator.module.object.QObjectType;
import com.guillaumevdn.questcreator.module.object.TimerObject;
import com.guillaumevdn.questcreator.module.quest.ActiveBranch;
import com.guillaumevdn.questcreator.module.quest.ObjectProgression;
import com.guillaumevdn.questcreator.module.quest.Quest;
import com.guillaumevdn.questcreator.util.JournalEntry;

public class ObjectServerJournalEntryAdd extends TimerObject {

	// base
	private PPString entryId = addComponent(new PPString("entry_id", this, null, true, SETTINGS_SLOT_START, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYIDLORE.getLines()));
	private PPString entryTitle = addComponent(new PPString("entry_title", this, null, true, SETTINGS_SLOT_START + 1, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYTITLELORE.getLines()));
	private PPString entryDetail = addComponent(new PPString("entry_detail", this, null, false, SETTINGS_SLOT_START + 2, EditorGUI.ICON_STRING, QCEditorLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYDETAILLORE.getLines()));

	public ObjectServerJournalEntryAdd(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_JOURNAL_ENTRY_ADD, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getEntryId() {
		return entryId;
	}

	public String getEntryId(Player parser) {
		return entryId.getParsedValue(parser);
	}

	public PPString getEntryTitle() {
		return entryTitle;
	}

	public String getEntryTitle(Player parser) {
		return entryTitle.getParsedValue(parser);
	}

	public PPString getEntryDetail() {
		return entryDetail;
	}

	public String getEntryDetail(Player parser) {
		return entryDetail.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, ActiveBranch activeBranch, ObjectProgression progress) {
	}

	@Override
	public BranchProgressAttemptResult progressAttempt(Quest quest, ActiveBranch activeBranch, ObjectProgression progress, List<UserInfo> affectedUsers, List<Player> affected) {
		// check progress conditions
		ProgressConditionsCheckResult progressResult = checkAndTakeProgressConditions(quest, activeBranch, progress);
		if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS)) {
			return BranchProgressAttemptResult.NONE;
		} else if (progressResult.equals(ProgressConditionsCheckResult.CANT_PROGRESS_GOTO)) {
			return BranchProgressAttemptResult.COMPLETE;
		}
		// progress conditions are valid, continue
		// set
		Player leader = quest.getLeader().toPlayer();
		final String entryId = getEntryId(leader);
		final String entryTitle = getEntryTitle(leader);
		final String entryDetail = getEntryDetail(leader);
		for (final UserInfo info : affectedUsers) {
			final QCUser user = QCUser.get(info);
			// online
			if (user != null) {
				addEntry(user, entryId, entryTitle, entryDetail);
			}
			// pull
			else {
				QuestCreator.inst().getData().getUsers().loadUser(info, new Callback() {
					@Override
					public void callback() {
						addEntry(user, entryId, entryTitle, entryDetail);
					}
				});
			}
		}
		// return
		progress.setCurrent(1D);
		return BranchProgressAttemptResult.COMPLETE;
	}

	private void addEntry(QCUser user, String entryId, String entryTitle, String entryDetail) {
		// add to journal
		user.addJournalEntry(new JournalEntry(entryId, entryTitle, entryDetail));
		// give if toggled and online
		if (user.isJournalToggle()) {
			Player pl = user.getInfo().toPlayer();
			if (pl != null) {
				QuestCreator.inst().getJournalUtils().give(pl);
			}
		}
	}

}
