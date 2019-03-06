package be.pyrrh4.questcreator.model.object.type.server;

import java.util.List;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.material.Mat;
import be.pyrrh4.pyrcore.lib.parseable.Parseable;
import be.pyrrh4.pyrcore.lib.parseable.editor.EditorGUI;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPBoolean;
import be.pyrrh4.pyrcore.lib.parseable.primitive.PPString;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.object.TimerObject;
import be.pyrrh4.questcreator.model.util.CallResult;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;
import be.pyrrh4.questcreator.util.JournalEntry;

public class ObjectServerJournalEntryAdd extends TimerObject {

	// base
	private PPString entryId = addComponent(new PPString("entry_id", this, null, true, 18, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYIDLORE.getLines()));
	private PPString entryTitle = addComponent(new PPString("entry_title", this, null, true, 19, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYTITLELORE.getLines()));
	private PPString entryDetail = addComponent(new PPString("entry_detail", this, null, false, 20, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYDETAILLORE.getLines()));
	private PPBoolean leaderOnly = addComponent(new PPBoolean("leader_only", this, "false", false, 21, EditorGUI.ICON_BOOLEAN, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ACTIONLEADERONLYLORE.getLines()));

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

	public PPBoolean getLeaderOnly() {
		return leaderOnly;
	}

	public Boolean getLeaderOnly(Player parser) {
		return leaderOnly.getParsedValue(parser);
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// set
		Player leader = quest.getLeader().getPlayer();
		String entryId = getEntryId(leader);
		String entryTitle = getEntryTitle(leader);
		String entryDetail = getEntryDetail(leader);
		Boolean leaderOnly = getLeaderOnly(leader);
		for (PCUser user : quest.getUsers(leaderOnly ? Utils.asList(QuestUserRole.LEADER) : null)) {
			QCUser qcUser = QCUser.get(user);
			qcUser.addJournalEntry(new JournalEntry(entryId, Utils.format(entryTitle), Utils.format(entryDetail)));
			if (qcUser.isJournalToggle()) {
				Player pl = user.getPlayer();
				if (pl != null) {
					QuestCreator.inst().getJournalUtils().give(pl);
				}
			}
		}
		// return
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
