package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerXpChange extends AbstractTimerQuestObject {

	// base
	public ObjectServerXpChange(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_XP_CHANGE, LocationSetting.Need.USELESS);
		registerSetting(new SettingEnum<Operation>("operation", "ADD", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingInteger("amount", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_AMOUNTLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(leader);
		Integer amount = getSettingInteger("amount").getParsed(leader);
		for (Player pl : PCUser.getOnlinePlayers(quest.getUsers())) {
			if (operation.equals(Operation.ADD)) {
				pl.giveExp(amount);
			} else if (operation.equals(Operation.SET)) {
				pl.setExp((float) amount);
			} else if (operation.equals(Operation.TAKE)) {
				float rem = pl.getExp() - ((float) amount);
				pl.setExp(rem < 0F ? 0F : rem);
			}
		}
		progress.setCurrent(1D);
		return CallResult.COMPLETE;
	}

	// operation
	public static enum Operation {
		ADD, SET, TAKE;
	}

}
