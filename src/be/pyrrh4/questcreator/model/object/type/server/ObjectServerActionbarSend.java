package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingString;
import be.pyrrh4.pyrcore.lib.messenger.Replacer;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.pyrcore.lib.versioncompat.Compat;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerActionbarSend extends AbstractTimerQuestObject {

	// base
	public ObjectServerActionbarSend(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_ACTIONBAR_SEND, LocationSetting.Need.USELESS);
		registerSetting(new SettingString("actionbar", "&a&lEver heard about QuestCreator ? :D", false, QCLocale.GUI_QUESTCREATOR_EDITOR_OBJECT_ACTIONBARLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		String actionbar = getSettingString("actionbar").getParsed(quest.getLeader().getPlayer());
		String line = Utils.fillPlaceholderAPI(quest.getLeader().getPlayer(), new Replacer(quest.getMessageReplacers(true, true)).apply(actionbar));
		for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
			Compat.INSTANCE.sendActionBar(pl, line);
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
