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

public class ObjectServerJournalEntryRemove extends TimerObject {

	// base
	private PPString entryId = addComponent(new PPString("entry_id", this, null, true, 18, EditorGUI.ICON_STRING, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYIDLORE.getLines()));

	public ObjectServerJournalEntryRemove(String id, Parseable parent, boolean mandatory, int editorSlot, Mat editorIcon, List<String> editorDescription) {
		super(id, QObjectType.SERVER_JOURNAL_ENTRY_REMOVE, parent, mandatory, editorSlot, editorIcon, editorDescription);
	}

	// get
	public PPString getEntryId() {
		return entryId;
	}

	public String getEntryId(Player parser) {
		return entryId.getParsedValue(parser);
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
		for (final UserInfo info : quest.getUsers(getForLeaderOnly(leader) ? Utils.asList(QuestUserRole.LEADER) : null)) {
			final QCUser user = QCUser.get(info);
			// online
			if (user != null) {
				removeEntry(user, entryId);
			}
			// pull
			else {
				QuestCreator.inst().getData().getUsers().loadUser(info, new Callback() {
					@Override
					public void callback() {
						removeEntry(user, entryId);
					}
				});
			}
		}
		// return
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

	private void removeEntry(QCUser user, String entryId) {
		// remove entries
		user.removeJournalEntries(entryId);
		// take if toggled and online
		if (user.isJournalToggle()) {
			Player pl = user.getInfo().toPlayer();
			if (pl != null) {
				QuestCreator.inst().getJournalUtils().give(pl.getPlayer());
			}
		}
	}

}
