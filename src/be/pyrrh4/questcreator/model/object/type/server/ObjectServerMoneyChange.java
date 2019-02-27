package be.pyrrh4.questcreator.model.object.type.server;

import org.bukkit.entity.Player;

import be.pyrrh4.pyrcore.PyrCore;
import be.pyrrh4.pyrcore.data.PCUser;
import be.pyrrh4.pyrcore.lib.loadable.Loadable;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingBoolean;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingEnum;
import be.pyrrh4.pyrcore.lib.loadable.setting.SettingInteger;
import be.pyrrh4.pyrcore.lib.util.Utils;
import be.pyrrh4.questcreator.QCLocale;
import be.pyrrh4.questcreator.QuestCreator;
import be.pyrrh4.questcreator.data.Quest;
import be.pyrrh4.questcreator.loadable.setting.complex.LocationSetting;
import be.pyrrh4.questcreator.model.object.AbstractTimerQuestObject;
import be.pyrrh4.questcreator.model.object.QObjectType;
import be.pyrrh4.questcreator.model.util.QuestUserRole;
import be.pyrrh4.questcreator.quest.BranchProgression;
import be.pyrrh4.questcreator.quest.ObjectProgression;

public class ObjectServerMoneyChange extends AbstractTimerQuestObject {

	// base
	public ObjectServerMoneyChange(Loadable<?> parent, String id) {
		super(parent, id, QObjectType.SERVER_MONEY_CHANGE, LocationSetting.Need.USELESS);
		registerSetting(new SettingEnum<Operation>("operation", "ADD", false, Operation.class, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_OPERATIONLORE.getLines()));
		registerSetting(new SettingInteger("value", "1", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_VALUELORE.getLines()));
		registerSetting(new SettingBoolean("leader_only", "false", false, QCLocale.GUI_QUESTCREATOR_EDITOR_GENERIC_ACTIONLEADERONLYLORE.getLines()));
	}

	// methods
	@Override
	public void initialize(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
	}

	@Override
	protected CallResult progressInner(Quest quest, BranchProgression activeBranch, ObjectProgression progress) {
		Player leader = quest.getLeader().getPlayer();
		Operation operation = getSettingEnum("operation", Operation.class).getParsed(leader);
		Integer value = getSettingInteger("value").getParsed(leader);
		Boolean leaderOnly = getSettingBoolean("leader_only").getParsed(leader);
		for (Player pl : PCUser.getOnlinePlayers(quest.getUsers(leaderOnly ? Utils.asList(QuestUserRole.LEADER) : Utils.emptyList(QuestUserRole.class)))) {
			if (operation.equals(Operation.ADD)) {
				if (PyrCore.inst().getVaultIntegration() != null) PyrCore.inst().getVaultIntegration().add(pl, value);
			} else if (operation.equals(Operation.SET)) {
				double current = PyrCore.inst().getVaultIntegration() == null ? 0D : PyrCore.inst().getVaultIntegration().get(pl);
				if (current < value) {
					if (PyrCore.inst().getVaultIntegration() != null) PyrCore.inst().getVaultIntegration().add(pl, value - current);
				} else if (current > value) {
					if (PyrCore.inst().getVaultIntegration() != null) PyrCore.inst().getVaultIntegration().take(pl, current - value);
				}
			} else if (operation.equals(Operation.TAKE)) {
				double balance = PyrCore.inst().getVaultIntegration().get(pl);
				if (balance < value) {
					if (PyrCore.inst().getVaultIntegration() != null) PyrCore.inst().getVaultIntegration().take(pl, balance);
					QuestCreator.inst().warning("Player " + pl.getName() + " hasn't enough money so only took " + Utils.round(balance) + " for object " + getId() + " of branch " + activeBranch.getBranchId() + " in quest " + quest.getModel().getId() + " (leader " + quest.getLeader().getOfflinePlayer().getName() + ")");
				} else {
					if (PyrCore.inst().getVaultIntegration() != null) PyrCore.inst().getVaultIntegration().take(pl, value);
				}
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
