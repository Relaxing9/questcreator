package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingDouble;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerPlayerDamage extends AbstractTimerQuestObject {

	// base
	public ObjectServerPlayerDamage(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_PLAYER_DAMAGE, LocationSetting.Need.USELESS);
		registerSetting(new SettingDouble("amount", "1.0", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Double amount = getSettingDouble("amount").getParsed(quest.getLeader().getPlayer());
		for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
			pl.damage(amount);
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

}
