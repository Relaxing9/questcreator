package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.QCUser;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerJournalEntryRemove extends AbstractTimerQuestObject {

	// base
	public ObjectServerJournalEntryRemove(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_JOURNAL_ENTRY_REMOVE, LocationSetting.Need.USELESS);
		registerSetting(new SettingString("entry_id", null, true, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ENTRYIDLORE.getLines()));
		registerSetting(new SettingBoolean("leader_only", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ACTIONLEADERONLYLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		// set
		Player leader = quest.getLeader().getPlayer();
		String entryId = getSettingString("entry_id").getParsed(leader);
		Boolean leaderOnly = getSettingBoolean("leader_only").getParsed(leader);
		for (PCUser user : quest.getUsers(leaderOnly ? Utils.asList(QuestUserRole.LEADER) : null)) {
			QCUser qcUser = QCUser.get(user);
			qcUser.removeJournalEntries(entryId);
			if (qcUser.isJournalToggle()) {
				Player pl = user.getPlayer();
				if (pl.isOnline()) {
					QuestCreator.inst().getJournalUtils().give(pl.getPlayer());
				}
			}
		}
		// return
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
