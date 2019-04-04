package be.guillaumevdn.questcreator.module.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.guillaumevdn.questcreator.QCLocale;
import be.guillaumevdn.questcreator.QuestCreator;
import be.guillaumevdn.questcreator.data.QCUser;
import be.guillaumevdn.questcreator.data.Quest;
import be.guillaumevdn.questcreator.module.CallResult;
import be.guillaumevdn.questcreator.module.QuestUserRole;
import be.guillaumevdn.questcreator.module.object.QObjectType;
import be.guillaumevdn.questcreator.module.object.TimerObject;
import be.guillaumevdn.questcreator.quest.BranchProgression;
import be.guillaumevdn.questcreator.quest.ObjectProgression;
import be.guillaumevdn.questcreator.util.JournalEntry;
import be.guillaumevdn.gcore.data.UserInfo;
import be.guillaumevdn.gcore.lib.data.DataManager.Callback;
import be.guillaumevdn.gcore.lib.material.Mat;
import be.guillaumevdn.gcore.lib.parseable.Parseable;
import be.guillaumevdn.gcore.lib.parseable.editor.EditorGUI;
import be.guillaumevdn.gcore.lib.parseable.primitive.PPString;
import be.guillaumevdn.gcore.lib.util.Utils;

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
