package be.pyrrh4.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.UserInfo;
import be.pyrrh4.pyrcore.lib.data.DataManager.Callback;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.module.CallResult;
import be.pyrrh4.questcreator.module.QuestUserRole;
import be.pyrrh4.questcreator.module.object.QObjectType;
import be.pyrrh4.questcreator.module.object.TimerObject;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import be.pyrrh4.questcreator.util.JournalEntry;

public class ObjectServerJournalEntryAdd extends TimerObject {

	// base
	private PPString entryId = addComponent(new PPString("entry_id", this, null, true, 18, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYIDLORE.getLines()));
	private PPString entryTitle = addComponent(new PPString("entry_title", this, null, true, 19, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYTITLELORE.getLines()));
	private PPString entryDetail = addComponent(new PPString("entry_detail", this, null, false, 20, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYDETAILLORE.getLines()));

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
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// set
		Player leader = quest.getLeader().toPlayer();
		final String entryId = getEntryId(leader);
		final String entryTitle = getEntryTitle(leader);
		final String entryDetail = getEntryDetail(leader);
		for (final UserInfo info : quest.getUsers(getForLeaderOnly(leader) ? Utils.asList(QuestUserRole.LEADER) : null)) {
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
		return CallResult.COMPLETE;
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
